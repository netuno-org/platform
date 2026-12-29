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
 * Group - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "group")
@LibraryDoc(
        title = "Group",
        introduction = "Management of the application groups and obtaining the authenticated user's group data."
)
public class Group extends ResourceBase {

    public int id = 0;
    public String uid = "";
    public String name = "";
    public String code = "";

    public Group(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }
    
    @ResourceEvent(type= ResourceEventType.BeforeServiceConfiguration)
    private void beforeServiceConfiguration() {
        load();
    }

    public Group load() {
        if (Auth.getGroup(getProteu(), getHili()) != null) {
            Values dbGroup = Auth.getGroup(getProteu(), getHili());
            id = dbGroup.getInt("id");
            uid = dbGroup.getString("uid");
            name = dbGroup.getString("name");
            code = dbGroup.getString("code");
        }
        return this;
    }

    @MethodDoc(
            description = "Gets the numeric identifier of the authenticated user's group.",
            howToUse = @SourceCodeDoc(
                    code = "// Group ID of the authenticated user.\n"
                            + "_log.info(`Group ID: ${_group.id()}`)"
            ),
            returnDescription = "ID (numeric identifier) of the logged-in user's group."
    )
    public int id() {
        Values group = Auth.getGroup(getProteu(), getHili());
        if (group != null) {
            return group.getInt("id");
        } else {
            throw new ResourceException("group.id():\nIs not authenticated.");
        }
    }

    @MethodDoc(
            description = "Gets the universally unique identifier (UUID) of the authenticated user's group.",
            howToUse = @SourceCodeDoc(
                    code = "// UUID of the authenticated user's group.\n"
                            + "_log.info(`Group UID: ${_group.uid()}`)"
            ),
            returnDescription = "UUID (universally unique identifier) of the logged-in user's group."
    )
    public String uid() {
        Values group = Auth.getGroup(getProteu(), getHili());
        if (group != null) {
            return group.getString("uid");
        } else {
            throw new ResourceException("group.uid():\nIs not authenticated.");
        }
    }

    @MethodDoc(
            description = "Gets the full name of the authenticated user's group.",
            howToUse = @SourceCodeDoc(
                    code = "// Name of the authenticated user's group.\n"
                            + "_log.info(`Group Name: ${_group.name()}`)"
            ),
            returnDescription = "Name of the logged-in user's group."
    )
    public String name() {
        Values group = Auth.getGroup(getProteu(), getHili());
        if (group != null) {
            return group.getString("name");
        } else {
            throw new ResourceException("group.name():\nIs not authenticated.");
        }
    }

    @MethodDoc(
            description = "Gets the alternative code of the authenticated user's group.",
            howToUse = @SourceCodeDoc(
                    code = "// Auxiliary code of the authenticated user's group.\n"
                            + "_log.info(`User Code: ${_group.code()}`)"
            ),
            returnDescription = "Auxiliary code of the logged-in user's group."
    )
    public String code() {
        Values group = Auth.getGroup(getProteu(), getHili());
        if (group != null) {
            return group.getString("code");
        } else {
            throw new ResourceException("group.code():\nIs not authenticated.");
        }
    }
    
    @MethodDoc(
            description = "Gets all the data information of the authenticated user's group.",
            howToUse = @SourceCodeDoc(
                    code = "// All information of the authenticated user's group.\n"
                            + "_out.json(_group.data())"
            ),
            returnDescription = "All data of the logged-in user's group."
    )
    public Values data() {
        return Auth.getGroup(getProteu(), getHili());
    }

    @MethodDoc(
            description = "Gets the list of data for all groups.",
            howToUse = @SourceCodeDoc(
                    code = "// Returns all existing groups.\n"
                            + "_out.json(_group.all())"
            ),
            returnDescription = "List of all data of all groups."
    )
    public List<Values> all() {
        List<Values> groups = Config.getDBBuilder(getProteu()).selectGroup("");
        return groups;
    }

    @MethodDoc(
            description = "The first result of the group search that has any occurrence in the data for the given term.",
            howToUse = @SourceCodeDoc(
                    code = "// The first group that has an email with @example.com.\n"
                            + "const group = _group.search(\"@example.com\")\n"
                            + "_out.json(group)"
            ),
            parameters = @ParameterDoc(name = "term", description = "Search key."),
            returnDescription = "Data of the found group."
    )
    public Values searchFirst(String term) {
        List<Values> groups = search(term);
        if (groups.size() == 1) {
            return groups.get(0);
        }
        return null;
    }
    
    @MethodDoc(
            description = "Searches for groups that have any occurrence in the data matching the given search text.",
            howToUse = @SourceCodeDoc(
                    code = "// Searches for groups with the name \"Example\".\n"
                            + "const groups = _group.search(\"Example\")\n"
                            + "for (const group of groups) {\n"
                            + "    _log.info(`Group found ${group.getString(\"name\")}`)\n"
                            + "}"
            ),
            parameters = @ParameterDoc(name = "term", description = "Search key."),
            returnDescription = "List of data of the found groups."
    )
    public List<Values> search(String term) {
        List<Values> groups = Config.getDBBuilder(getProteu()).selectGroupSearch(
                term
        );
        return groups;
    }

    @MethodDoc(
            description = "Gets the data of a group from its ID (numeric identifier).",
            howToUse = @SourceCodeDoc(
                    code = "// Group obtained from the ID.\n"
                            + "const group = _group.get(1)\n"
                            + "_out.json(group)"
            ),
            parameters = @ParameterDoc(name = "id", description = "Numeric identifier of the group."),
            returnDescription = "Data of the found group."
    )
    public Values get(long id) {
        List<Values> groups = Config.getDBBuilder(getProteu()).selectGroup(
                Long.toString(id)
        );
        if (groups.size() == 1) {
            return groups.get(0);
        }
        return null;
    }

    @MethodDoc(
            description = "Gets the data of a group from its ID (numeric identifier) or UUID (universally unique identifier).",
            howToUse = @SourceCodeDoc(
                    code = "// Group obtained from the UID.\n"
                            + "const group = _group.get(\"0dd572b8-7841-4977-80de-abb9660a0df0\")\n"
                            + "_out.json(group)"
            ),
            parameters = @ParameterDoc(name = "idOrUid", description = "Can be either a group ID or UID."),
            returnDescription = "Data of the found group."
    )
    public Values get(String idOrUid) {
        if (!idOrUid.matches("^\\d+$")) {
            return get(Integer.parseInt(idOrUid));
        }
        Values group = Config.getDBBuilder(getProteu()).getGroupByUId(
                idOrUid
        );
        return group;
    }

    @MethodDoc(
            description = "Gets the data of a group from its email.",
            howToUse = @SourceCodeDoc(
                    code = "// Group obtained from the email.\n"
                            + "const group = _group.firstByMail(\"group@example.com\")\n"
                            + "_out.json(group)"
            ),
            parameters = @ParameterDoc(name = "mail", description = "Email of the group."),
            returnDescription = "Data of the group found by email."
    )
    public Values firstByMail(String mail) throws SQLException {
        DB db = new DB(getProteu(), getHili());
        return db.queryFirst("select * from netuno_group where " + db.escape("mail") + " = '" + db.sanitize(mail) + "'");
    }
    
    @MethodDoc(
            description = "Gets the data of a group from its name.",
            howToUse = @SourceCodeDoc(
                    code = "// Group that has the name.\n"
                            + "const group = _group.firstByName(\"Example\")\n"
                            + "_out.json(group)"
            ),
            parameters = @ParameterDoc(name = "name", description = "Name of the group."),
            returnDescription = "Data of the group found by name."
    )
    public Values firstByName(String name) throws SQLException {
        DB db = new DB(getProteu(), getHili());
        return db.queryFirst("select * from netuno_group where name = '"+ db.sanitize(name) +"'");
    }

    @MethodDoc(
            description = "Gets the data of a group from its alternative code.",
            howToUse = @SourceCodeDoc(
                    code = "// Group that has the example code.\n"
                            + "const group = _group.firstByCode(\"example\")\n"
                            + "_out.json(group)"
            ),
            parameters = @ParameterDoc(name = "code", description = "Alternative code that the group may have associated."),
            returnDescription = "Data of the group found by the alternative code."
    )
    public Values firstByCode(String code) throws SQLException {
        DB db = new DB(getProteu(), getHili());
        return db.queryFirst("select * from netuno_group where code = '"+ db.sanitize(code) +"'");
    }

    @MethodDoc(
            description = "Gets all groups from the alternative code.",
            howToUse = @SourceCodeDoc(
                    code = "// Logs the groups that have the example code.\n"
                            + "const groups = _group.allByCode(\"example\")\n"
                            + "for (const group of groups) {\n"
                            + "    _log.info(`Group ${group.getString(\"name\")}`)\n"
                            + "}"
            ),
            parameters = @ParameterDoc(
                    name = "code",
                    description = "Alternative code that the groups may have associated."
            ),
            returnDescription = "List of groups found for the alternative code."
    )
    public List<Values> allByCode(String code) throws SQLException {
        DB db = new DB(getProteu(), getHili());
        return db.query("select * from netuno_group where code = '"+ db.sanitize(code) +"'");
    }

    @MethodDoc(
            description = "Creates the new group.",
            howToUse = @SourceCodeDoc(
                    code = "// Create a new group:\n"
                            + "_group.create(\n"
                            + "    _val.map()\n"
                            + "        .set(\"name\", \"Example\")\n"
                            + "        .set(\"mail\", \"group@example.com\")\n"
                            + "        // It is optional to define an auxiliary alternative code:\n"
                            + "        .set(\"code\", \"example-alternative-identification\")\n"
                            + ")"
            ),
            parameters = @ParameterDoc(name = "groupData", description = "Data of the group to be created."),
            returnDescription = "ID of the group that was created."
    )
    public long create(Values groupData) {
        return Config.getDBBuilder(getProteu()).insertGroup(
                groupData
        );
    }
    
    @MethodDoc(
            description = "Creates the group if it does not exist yet.",
            howToUse = @SourceCodeDoc(
                    code = "// Create a new group if it does not exist yet:\n"
                            + "_group.createIfNotExists(\n"
                            + "    _val.map()\n"
                            + "        .set(\"name\", \"Example\")\n"
                            + "        .set(\"mail\", \"group@example.com\")\n"
                            + "        // It is optional to define an auxiliary alternative code:\n"
                            + "        .set(\"code\", \"example-alternative-identification\")\n"
                            + ")"
            ),
            parameters = @ParameterDoc(
                    name = "groupData",
                    description = "Data of the group to be created if it does not exist yet."
            ),
            returnDescription = "It was successfully created."
    )
    public boolean createIfNotExists(Values groupData) throws SQLException {
        if (firstByName(groupData.getString("name")) != null) {
            return false;
        }
        if (!groupData.getString("code").isEmpty()) {
            if (firstByCode(groupData.getString("code")) != null) {
                return false;
            }
        }
        Config.getDBBuilder(getProteu()).insertGroup(
                groupData
        );
        return true;
    }

    @MethodDoc(
            description = "Updates the group data for the given ID.",
            howToUse = @SourceCodeDoc(
                    code = "// Updates the group:\n"
                            + "const group = _group.firstByMail(\"group@example.com\")\n"
                            + "group.set(\"name\", \"New Name\")\n"
                            + "_group.update(\n"
                            + "    group\n"
                            + ")"
            ),
            parameters = @ParameterDoc(
                    name = "userData",
                    description = "Group data to update the information stored in the database."
            ),
            returnDescription = "It was successfully updated."
    )
    public boolean update(Values userData) {
        return update(userData.getInt("id"), userData);
    }

    @MethodDoc(
            description = "Updates the group data for the given ID.",
            howToUse = @SourceCodeDoc(
                    code = "// Updates the group:\n"
                            + "const group = _group.firstByMail(\"group@example.com\")\n"
                            + "group.set(\"name\", \"New Name\")\n"
                            + "_group.update(\n"
                            + "    group.getInt(\"id\"),\n"
                            + "    group\n"
                            + ")"
            ),
            parameters = {
                    @ParameterDoc(name = "id", description = "The group ID (numeric identifier)."),
                    @ParameterDoc(
                            name = "groupData",
                            description = "Group data to update the information stored in the database."
                    )
            },
            returnDescription = "It was successfully updated."
    )
    public boolean update(int id, Values groupData) {
        String group_id = Integer.toString(id);
        return Config.getDBBuilder(getProteu()).updateGroup(
                group_id,
                groupData
        );
    }

    @MethodDoc(
            description = "Removes the group for the given ID.",
            howToUse = @SourceCodeDoc(
                    code = "// Removes the group:\n"
                            + "const group = _group.firstByCode(\"example\")\n"
                            + "_group.remove(\n"
                            + "    group.getInt(\"id\")\n"
                            + ")"
            ),
            parameters = @ParameterDoc(name = "id", description = "The group ID (numeric identifier)."),
            returnDescription = "It was successfully deleted."
    )
    public boolean remove(int id) {
        String group_id = Integer.toString(id);
        return Config.getDBBuilder(getProteu()).deleteUser(
                group_id
        );
    }

}
