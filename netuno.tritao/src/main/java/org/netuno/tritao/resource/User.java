/*
 * Licensed to the Netuno.org under one or more
 * contributor license agreements. See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The Netuno.org licenses this file to You under the Apache License, Version
 * 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.netuno.tritao.resource;

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.tritao.auth.Auth;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.db.Builder;
import org.netuno.tritao.hili.Hili;

import java.sql.SQLException;
import java.util.List;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;
import org.netuno.library.doc.SourceCodeDoc;
import org.netuno.library.doc.SourceCodeTypeDoc;
import org.netuno.tritao.resource.event.ResourceEvent;
import org.netuno.tritao.resource.event.ResourceEventType;
import org.netuno.tritao.resource.util.ResourceException;

/**
 * User - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "user")
@LibraryDoc(
        title = "User",
        introduction = "Management of the users of the application and obtaining the data of the authenticated user."
)
public class User extends ResourceBase {

    public int id = 0;
    public String uid = "";
    public String user = "";
    public String name = "";
    public String code = "";

    public User(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }
    
    @ResourceEvent(type= ResourceEventType.BeforeServiceConfiguration)
    private void beforeServiceConfiguration() {
        load();
    }

    public User load() {
        Values userData = Auth.getUser(getProteu(), getHili());
        if (userData != null) {
             id = userData.getInt("id");
             uid = userData.getString("uid");
             user = userData.getString("user");
             name = userData.getString("name");
             code = userData.getString("code");
        }
        return this;
    }

    @MethodDoc(
            description = "Gets the numeric identifier of who is authenticated.",
            howToUse = @SourceCodeDoc(
                    code = "// Authenticated user ID.\n"
                            + "_log.info(`User ID: ${_user.id()}`)"
            ),
            returnDescription = "ID (numeric identifier) of the logged in user."
    )
    public int id() {
        Values user = Auth.getUser(getProteu(), getHili());
        if (user != null) {
            return user.getInt("id");
        } else {
            throw new ResourceException("user.id():\nIs not authenticated.");
        }
    }

    @MethodDoc(
            description = "Gets the universal unique identifier of who is authenticated.",
            howToUse = @SourceCodeDoc(
                    code = "// UUID of the authenticated user.\n"
                            + "_log.info(`User UID: ${_user.uid()}`)"
            ),
            returnDescription = "UUID (universal unique identifier) of the logged in user."
    )
    public String uid() {
        Values user = Auth.getUser(getProteu(), getHili());
        if (user != null) {
            return user.getString("uid");
        } else {
            throw new ResourceException("user.uid():\nIs not authenticated.");
        }
    }

    @MethodDoc(
            description = "Gets the username of who is authenticated.",
            howToUse = @SourceCodeDoc(
                    code = "// Authenticated username.\n"
                            + "_log.info(`Username: ${_user.user()}`)"
            ),
            returnDescription = "Username of the logged in user."
    )
    public String user() {
        Values user = Auth.getUser(getProteu(), getHili());
        if (user != null) {
            return user.getString("user");
        } else {
            throw new ResourceException("user.user():\nIs not authenticated.");
        }
    }

    @MethodDoc(
            description = "Gets the full name of the user who is authenticated.",
            howToUse = @SourceCodeDoc(
                    code = "// Authenticated user name.\n"
                            + "_log.info(`Full name of the User: ${_user.name()}`)"
            ),
            returnDescription = "Full name of the logged in user."
    )
    public String name() {
        Values user = Auth.getUser(getProteu(), getHili());
        if (user != null) {
            return user.getString("name");
        } else {
            throw new ResourceException("user.name():\nIs not authenticated.");
        }
    }

    @MethodDoc(
            description = "Gets the alternative code of the user who is authenticated.",
            howToUse = @SourceCodeDoc(
                    code = "// Auxiliary code of the authenticated user.\n"
                            + "_log.info(`User Code: ${_user.code()}`)"
            ),
            returnDescription = "Auxiliary code of the logged user."
    )
    public String code() {
        Values user = Auth.getUser(getProteu(), getHili());
        if (user != null) {
            return user.getString("code");
        } else {
            throw new ResourceException("user.code():\nIs not authenticated.");
        }
    }

    @MethodDoc(
            description = "Gets all the data information of the user who is authenticated.",
            howToUse = @SourceCodeDoc(
                    code = "// All information of the authenticated user.\n"
                            + "_out.json(_user.data())"
            ),
            returnDescription = "All data of the logged user."
    )
    public Values data() {
        return Auth.getUser(getProteu(), getHili());
    }

    @MethodDoc(
            description = "Gets the list of data for all users.",
            howToUse = @SourceCodeDoc(
                    code = "// Returns all existing users.\n"
                            + "_out.json(_user.all())"
            ),
            returnDescription = "List of all data for all users."
    )
    public List<Values> all() {
        List<Values> users = Config.getDBBuilder(getProteu()).selectUserSearch("");
        return users;
    }
    
    @MethodDoc(
            description = "The first result of the user search that has any occurrence in the data for the given search term.",
            howToUse = @SourceCodeDoc(
                    code = "// The first user to have an e-mail with @example.com.\n"
                            + "const user = _user.search(\"@example.com\")\n"
                            + "_out.json(user)"
            ),
            parameters = @ParameterDoc(name = "term", description = "Search key."),
            returnDescription = "User data found."
    )
    public Values searchFirst(String term) {
        List<Values> users = search(term);
        if (users.size() > 0) {
            return users.get(0);
        }
        return null;
    }

    @MethodDoc(
            description = "Searches for users who have any occurrence in their data matching the given search text.",
            howToUse = @SourceCodeDoc(
                    code = "// Searches for users with the surname \"Last Name\".\n"
                            + "const users = _user.search(\"Last Name\")\n"
                            + "for (const user of users) {\n"
                            + "    _log.info(`User found ${user.getString(\"name\")}`)\n"
                            + "}"
            ),
            parameters = @ParameterDoc(name = "term", description = "Search key."),
            returnDescription = "List of user data found."
    )
    public List<Values> search(String term) {
        List<Values> users = Config.getDBBuilder(getProteu()).selectUserSearch(
                term
        );
        return users;
    }

    @MethodDoc(
            description = "Gets a user's data from the ID (numeric identifier).",
            howToUse = @SourceCodeDoc(
                    code = "// User obtained from the ID.\n"
                            + "const user = _user.get(1)\n"
                            + "_out.json(user)"
            ),
            parameters = @ParameterDoc(name = "id", description = "Numeric identifier of the user."),
            returnDescription = "User data found."
    )
    public Values get(long user) {
        return Config.getDBBuilder(getProteu()).getUserById(Long.toString(user));
    }

    @MethodDoc(
            description = "Gets a user's data from the ID (numeric identifier), the UUID (universal unique identifier) or the username.",
            howToUse = @SourceCodeDoc(
                    code = "// User obtained from the UUID.\n"
                            + "const user = _user.get(\"7901e01c-c53e-42c2-980d-9f928090422f\")\n"
                            + "_out.json(user)"
            ),
            parameters = @ParameterDoc(
                    name = "idOrUidOrUsername",
                    description = "It can be either an ID, or a UUID, or the username."
            ),
            returnDescription = "User data found."
    )
    public Values get(String idOrUidOrUsername) {
        if (idOrUidOrUsername.matches("^\\d+$")) {
            return Config.getDBBuilder(getProteu()).getUserById(idOrUidOrUsername);
        }
        Values user = Config.getDBBuilder(getProteu()).getUser(idOrUidOrUsername);
        if (user == null) {
            user = Config.getDBBuilder(getProteu()).getUserByUId(
                    idOrUidOrUsername
            );
        }
        return user;
    }

    @MethodDoc(
            description = "Gets a user's data from the username, the same name used in the login.",
            howToUse = @SourceCodeDoc(
                    code = "// User from username.\n"
                            + "const user = _user.firstByUser(\"username\")\n"
                            + "_out.json(user)"
            ),
            parameters = @ParameterDoc(name = "user", description = "Username of the user."),
            returnDescription = "User data found with username."
    )
    public Values firstByUser(String user) throws SQLException {
        DB db = new DB(getProteu(), getHili());
        return db.queryFirst("select * from netuno_user where " + db.escape("user") + " = '" + db.sanitize(user) + "'");
    }

    @MethodDoc(
            description = "Retrieves a user's data from email.",
            howToUse = @SourceCodeDoc(
                    code = "// User obtained from email.\n"
                            + "const user = _user.firstByMail(\"user@example.com\")\n"
                            + "_out.json(user)"
            ),
            parameters = @ParameterDoc(name = "mail", description = "User e-mail."),
            returnDescription = "User data found with the email."
    )
    public Values firstByMail(String mail) throws SQLException {
        DB db = new DB(getProteu(), getHili());
        return db.queryFirst("select * from netuno_user where " + db.escape("mail") + " = '" + db.sanitize(mail) + "'");
    }

    @MethodDoc(
            description = "Gets a user's data from the full name.",
            howToUse = @SourceCodeDoc(
                    code = "// User who has the full name.\n"
                            + "const user = _user.firstByName(\"Full Name\")\n"
                            + "_out.json(user)"
            ),
            parameters = @ParameterDoc(name = "name", description = "Full name of the user."),
            returnDescription = "User data found with full name."
    )
    public Values firstByName(String name) throws SQLException {
        DB db = new DB(getProteu(), getHili());
        return db.queryFirst("select * from netuno_user where name = '" + db.sanitize(name) + "'");
    }

    @MethodDoc(
            description = "Gets a user's data from the alternate code.",
            howToUse = @SourceCodeDoc(
                    code = "// User who has the sample code.\n"
                            + "const user = _user.firstByCode(\"sample\")\n"
                            + "_out.json(user)"
            ),
            parameters = @ParameterDoc(name = "code", description = "Alternative code that the user may have associated."),
            returnDescription = "User data found with the alternative code."
    )
    public Values firstByCode(String code) throws SQLException {
        DB db = new DB(getProteu(), getHili());
        return db.queryFirst("select * from netuno_user where code = '" + db.sanitize(code) + "'");
    }

    @MethodDoc(
            description = "Gets all users from the alternative code.",
            howToUse = @SourceCodeDoc(
                    code = "// Lists users who have the sample code in the log.\n"
                            + "const users = _user.allByCode(\"sample\")\n"
                            + "for (const user of users) {\n"
                            + "    _log.info(`User ${user.getString(\"name\")}`)\n"
                            + "}"
            ),
            parameters = @ParameterDoc(name = "code", description = "Alternative code that users may have associated."),
            returnDescription = "List of users found for the alternative code."
    )
    public List<Values> allByCode(String code) throws SQLException {
        DB db = new DB(getProteu(), getHili());
        return db.query("select * from netuno_user where code = '" + db.sanitize(code) + "'");
    }

    @MethodDoc(
            description = "Creates the new user.",
            howToUse = @SourceCodeDoc(
                    code = "// Create a new user:\n"
                            + "const group = _group.firstByCode(\"sample\")\n"
                            + "_user.create(\n"
                            + "    _val.map()\n"
                            + "        .set(\"name\", \"Full Name\")\n"
                            + "        .set(\"mail\", \"user@sample.com\")\n"
                            + "        .set(\"user\", \"username\")\n"
                            + "        .set(\"pass\", \"SecretPassword123\")\n"
                            + "        .set(\"group_id\", group.getInt(\"id\"))\n"
                            + "        // It is optional to define an auxiliary alternative code:\n"
                            + "        .set(\"code\", \"example-alternative-identification\")\n"
                            + ")"
            ),
            parameters = @ParameterDoc(name = "dataUser", description = "Data of the user to be created."),
            returnDescription = "User ID that was created."
    )
    public long create(Values userData) {
        if (userData.hasKey("user") && userData.hasKey("pass")) {
            userData.set("pass", Config.getPasswordBuilder(getProteu()).getCryptPassword(
                    getProteu(),
                    getHili(),
                    userData.getString("user"),
                    userData.getString("pass")
            ));
        }
        return Config.getDBBuilder(getProteu()).insertUser(
                userData
        );
    }

    @MethodDoc(
            description = "Creates the user if it does not exist yet.",
            howToUse = @SourceCodeDoc(
                    code = "// Create a new user if it doesn't exist yet:\n"
                            + "const group = _group.firstByCode(\"generic\")\n"
                            + "_user.createIfNotExists(\n"
                            + "    _val.map()\n"
                            + "        .set(\"name\", \"Full Name\")\n"
                            + "        .set(\"mail\", \"user@sample.com\")\n"
                            + "        .set(\"user\", \"username\")\n"
                            + "        .set(\"pass\", \"SecretPassword123\")\n"
                            + "        .set(\"group_id\", group.getInt(\"id\"))\n"
                            + "        // It is optional to define an auxiliary alternative code:\n"
                            + "        .set(\"code\", \"example-alternative-identification\")\n"
                            + ")"
            ),
            parameters = @ParameterDoc(
                    name = "userData",
                    description = "Data of the user to be created if it does not exist yet."
            ),
            returnDescription = "It was successfully created."
    )
    public boolean createIfNotExists(Values userData) throws SQLException {
        if (get(userData.getString("user")) != null) {
            return false;
        }
        if (firstByName(userData.getString("name")) != null) {
            return false;
        }
        if (!userData.getString("code").isEmpty()) {
            if (firstByCode(userData.getString("code")) != null) {
                return false;
            }
        }
        if (userData.hasKey("user") && userData.hasKey("pass")) {
            userData.set("pass", Config.getPasswordBuilder(getProteu()).getCryptPassword(
                    getProteu(),
                    getHili(),
                    userData.getString("user"),
                    userData.getString("pass")
            ));
        }
        Config.getDBBuilder(getProteu()).insertUser(
                userData
        );
        return true;
    }

    @MethodDoc(
            description = "Updates user data for the ID defined in the provided data structure.",
            howToUse = @SourceCodeDoc(
                    code = "// Updates the user:\n"
                            + "const userData = _user.firstByMail(\"user.mail@example.com\")\n"
                            + "userData.set(\"pass\", \"NewSecretPassword123\")\n"
                            + "_user.update(\n"
                            + "    userData,\n"
                            + "    true\n"
                            + ")"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "userData",
                            description = "User data to update the information stored in the database."
                    ),
                    @ParameterDoc(
                            name = "changePassword",
                            description = "Whether the password should be changed."
                    )
            },
            returnDescription = "It was successfully updated."
    )
    public boolean update(Values userData, boolean changePassword) {
        return update(userData.getInt("id"), userData, changePassword);
    }
    public boolean update(Values userData) {
        return update(userData, false);
    }

    @MethodDoc(
            description = "Updates user data for the provided ID.",
            howToUse = @SourceCodeDoc(
                    code = "// Updates the user:\n"
                            + "const userData = _user.firstByMail(\"user.mail@example.com\")\n"
                            + "userData.set(\"pass\", \"NewSecretPassword123\")\n"
                            + "_user.update(\n"
                            + "    userData.getInt(\"id\"),\n"
                            + "    userData,\n"
                            + "    true\n"
                            + ")"
            ),
            parameters = {
                    @ParameterDoc(name = "id", description = "The user's ID (numeric identifier)."),
                    @ParameterDoc(
                            name = "userData",
                            description = "User data to update the information stored in the database."
                    ),
                    @ParameterDoc(
                            name = "changePassword",
                            description = "Whether the password should be changed."
                    )
            },
            returnDescription = "It was successfully updated."
    )
    public boolean update(int id, Values userData, boolean changePassword) {
        String user_id = get(id).getString("id");
        if (changePassword && userData.hasKey("user") && userData.hasKey("pass")) {
            userData.set("pass", Config.getPasswordBuilder(getProteu()).getCryptPassword(
                    getProteu(),
                    getHili(),
                    userData.getString("user"),
                    userData.getString("pass")
            ));
        } else {
            userData.unset("pass");
        }
        return Config.getDBBuilder(getProteu()).updateUser(
                user_id,
                userData
        );
    }
    
    public boolean update(int id, Values userData) {
        return update(id, userData, false);
    }

    @MethodDoc(
            description = "Removes the user referring to the provided ID.",
            howToUse = @SourceCodeDoc(
                    code = "// Removes the user:\n"
                            + "const user = _user.firstByCode(\"sample\")\n"
                            + "_user.remove(\n"
                            + "    user.getInt(\"id\")\n"
                            + ")"
            ),
            parameters = @ParameterDoc(name = "id", description = "The user's ID (numeric identifier)."),
            returnDescription = "It was successfully deleted."
    )
    public boolean remove(int id) {
        return Config.getDBBuilder(getProteu()).deleteUser(
                Integer.toString(id)
        );
    }

    public boolean hasProvider(String providerCode) {
        return hasProvider(id, providerCode);
    }

    public boolean hasProvider(int userId, String providerCode) {
        Builder dbBuilder = Config.getDBBuilder(getProteu());
        Values dbProvider = dbBuilder.getAuthProviderByCode(providerCode);
        if (dbProvider == null) {
            throw new ResourceException("The provider code "+ providerCode +" was not found.");
        }
        return dbBuilder.hasAuthProviderUserByUser(dbBuilder.getAuthProviderByCode(providerCode).getString("id"), Integer.toString(userId));
    }

    public Values allProvidersData() {
        return allProvidersData(id);
    }

    public Values allProvidersData(int userId) {
        return new Values(Config.getDBBuilder(getProteu()).allAuthProviderUserByUser(Integer.toString(userId)));
    }

    public Values providerData(String providerCode) {
        return providerData(id, providerCode);
    }

    public Values providerData(int userId, String providerCode) {
        Builder dbBuilder = Config.getDBBuilder(getProteu());
        Values dbProvider = dbBuilder.getAuthProviderByCode(providerCode);
        if (dbProvider == null) {
            throw new ResourceException("The provider code "+ providerCode +" was not found.");
        }
        return dbBuilder.getAuthProviderUserByUser(dbProvider.getString("id"), Integer.toString(userId));
    }

    public Values providerDataByUid(String uid) {
        Builder dbBuilder = Config.getDBBuilder(getProteu());
        return dbBuilder.getAuthProviderUserByUid(uid);
    }

    public boolean password(int id, String password) {
        return setPassword(id, password);
    }

    public boolean password(String password) {
        return setPassword(password);
    }

    public boolean setPassword(int id, String password) {
        Values userData = get(id);
        String userId = userData.getString("id");
        return Config.getDBBuilder(getProteu()).updateUser(
                userId,
                new Values()
                        .set("pass", Config.getPasswordBuilder(getProteu()).getCryptPassword(
                                getProteu(),
                                getHili(),
                                userData.getString("user"),
                                password
                        ))
        );
    }

    public boolean setPassword(String password) {
        return setPassword(id, password);
    }

    public boolean noPassword(int id, boolean active) {
        return setNoPassword(id, active);
    }

    public boolean noPassword(boolean active) {
        return setNoPassword(active);
    }

    public boolean setNoPassword(int id, boolean active) {
        Values userData = get(id);
        String userId = userData.getString("id");
        return Config.getDBBuilder(getProteu()).updateUser(
                userId,
                new Values()
                        .set("no_pass", active)
                        .set("pass", "")
        );
    }

    public boolean setNoPassword(boolean active) {
        return setNoPassword(id, active);
    }

    public boolean providerLDAP(int id, boolean active) {
        return setProviderLDAP(id, active);
    }

    public boolean providerLDAP(boolean active) {
        return setProviderLDAP(active);
    }

    public boolean setProviderLDAP(int id, boolean active) {
        Values userData = get(id);
        Values dbUserProviderLDAP = Config.getDBBuilder(getProteu()).getAuthProviderUserByCode(userData.getString("id"), "ldap");
        if (active && dbUserProviderLDAP == null) {
            Config.getDBBuilder(getProteu()).insertAuthProviderUser(
                    new Values()
                            .set("user_id", userData.getInt("id"))
                            .set("provider_id", Config.getDBBuilder(getProteu()).getAuthProviderByCode("ldap").getInt("id"))
                            .set("code", "")
            );
            return true;
        } else if (!active && dbUserProviderLDAP != null) {
            Config.getDBBuilder(getProteu()).deleteAuthProviderUser(dbUserProviderLDAP.getString("id"));
            return true;
        }
        return false;
    }

    public boolean setProviderLDAP(boolean active) {
        return setProviderLDAP(id, active);
    }

    public boolean checkAuthHistoryConsecutiveFailure(int id) {
        return Config.getDBBuilder(getProteu()).checkAuthHistoryConsecutiveFailure(Integer.toString(id));
    }

    public boolean authHistoryLatestIsLocked() {
        return authHistoryLatestIsLocked(id());
    }

    public boolean authHistoryLatestIsLocked(int userId) {
        return authHistoryLatest(userId).getBoolean("lock");
    }

    public Values authHistoryLatest() {
        return authHistoryLatest(id());
    }

    public Values authHistoryLatest(int userId) {
        return Config.getDBBuilder(getProteu()).getAuthHistoryUserLatest(Integer.toString(id));
    }

    public void authHistoryForceUnlock() {
        authHistoryForceUnlock(id());
    }

    public void authHistoryForceUnlock(int userId) {
        Config.getDBBuilder(getProteu()).authHistoryForceUnlock(Integer.toString(id), getProteu().getClientIP());
    }

}
