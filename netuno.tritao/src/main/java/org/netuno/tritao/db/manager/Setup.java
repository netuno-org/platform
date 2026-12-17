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

package org.netuno.tritao.db.manager;

import com.vdurmont.emoji.EmojiParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.db.builder.BuilderBase;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.db.DBError;

import java.util.List;

/**
 * Database Setup
 * @author Eduardo Fonseca Velasques - @eduveks
 */
public class Setup extends ManagerBase {
    private static Logger logger = LogManager.getLogger(Setup.class);

    public Setup(BuilderBase base) {
        super(base);
    }

    public Setup(Proteu proteu, Hili hili) {
        super(proteu, hili, "default");
    }

    public Setup(Proteu proteu, Hili hili, String key) {
        super(proteu, hili, key);
    }

    public void run() {
        try {
            DBCheckExists checkExists = new DBCheckExists(this);
            DBIndex index = new DBIndex(this);

            DBSequence sequence = new DBSequence(this)
                    .renameIfExists("tritao_table_id", "netuno_table_id")
                    .renameIfExists("tritao_design_id", "netuno_design_id")
                    .renameIfExists("tritao_group_id", "netuno_group_id")
                    .renameIfExists("tritao_user_id", "netuno_user_id")
                    .renameIfExists("tritao_group_rules_id", "netuno_group_rule_id")
                    .renameIfExists("tritao_user_rules_id", "netuno_user_rule_id")
                    .renameIfExists("tritao_client_id", "netuno_client_id")
                    .renameIfExists("tritao_client_hits_id", "netuno_client_hit_id")
                    .renameIfExists("tritao_log_id", "netuno_log_id")
                    .renameIfExists("tritao_statistic_type_id", "netuno_statistic_type_id")
                    .renameIfExists("tritao_statistic_moment_id", "netuno_statistic_moment_id")
                    .renameIfExists("tritao_statistic_avarage_id", "netuno_statistic_avarage_id");

            DBTable table = new DBTable(this)
                    .renameIfExists("tritao_table", "netuno_table")
                    .renameIfExists("tritao_design", "netuno_design")
                    .renameIfExists("tritao_group", "netuno_group")
                    .renameIfExists("tritao_user", "netuno_user")
                    .renameIfExists("tritao_group_rules", "netuno_group_rule")
                    .renameIfExists("tritao_user_rules", "netuno_user_rule")
                    .renameIfExists("tritao_client", "netuno_client")
                    .renameIfExists("tritao_client_hits", "netuno_client_hit")
                    .renameIfExists("tritao_log", "netuno_log")
                    .renameIfExists("tritao_statistic_type", "netuno_statistic_type")
                    .renameIfExists("tritao_statistic_moment", "netuno_statistic_moment")
                    .renameIfExists("tritao_statistic_avarage", "netuno_statistic_avarage");

            table.drop("tritao_user_tokens");
            sequence.drop("tritao_user_tokens_id");

            table.syncAutoIncrementIds();

            new DBColumn(this)
                    .renameIfExists("netuno_group", "tritao_group", "netuno_group");

            table.create("netuno_app",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("name").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("config").setType(DBColumn.Type.TEXT).setNotNull(false).setDefault(),
                    table.newColumn().setName("extra").setType(DBColumn.Type.TEXT).setNotNull(false).setDefault()
            );
            sequence.create("netuno_app_id");
            
            table.create("netuno_app_table",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("app_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("table_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault()
            );
            index.create("netuno_app_table", "app_id");
            index.create("netuno_app_table", "table_id");
            sequence.create("netuno_app_table_id");
            
            table.create("netuno_app_meta",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("key").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("value").setType(DBColumn.Type.TEXT).setNotNull(false).setDefault()
            );
            sequence.create("netuno_app_meta_id");

            if (checkExists.column("netuno_table", "displayname")) {
                new DBColumn(this)
                        .renameIfExists("netuno_table", "displayname", "title");
            }

            table.create("netuno_table",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("name").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("title").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("description").setType(DBColumn.Type.TEXT),
                    table.newColumn().setName("user_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("group_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("js").setType(DBColumn.Type.TEXT),
                    table.newColumn().setName("report").setType(DBColumn.Type.BOOLEAN).setDefault(),
                    table.newColumn().setName("show_id").setType(DBColumn.Type.BOOLEAN).setDefault(true),
                    table.newColumn().setName("control_active").setType(DBColumn.Type.BOOLEAN).setDefault(true),
                    table.newColumn().setName("control_user").setType(DBColumn.Type.BOOLEAN).setDefault(),
                    table.newColumn().setName("control_group").setType(DBColumn.Type.BOOLEAN).setDefault(),
                    table.newColumn().setName("export_xls").setType(DBColumn.Type.BOOLEAN).setDefault(true),
                    table.newColumn().setName("export_xml").setType(DBColumn.Type.BOOLEAN).setDefault(true),
                    table.newColumn().setName("export_json").setType(DBColumn.Type.BOOLEAN).setDefault(true),
                    table.newColumn().setName("export_id").setType(DBColumn.Type.BOOLEAN).setDefault(true),
                    table.newColumn().setName("export_uid").setType(DBColumn.Type.BOOLEAN).setDefault(true),
                    table.newColumn().setName("export_lastchange").setType(DBColumn.Type.BOOLEAN).setDefault(true),
                    table.newColumn().setName("big").setType(DBColumn.Type.BOOLEAN).setDefault(),
                    table.newColumn().setName("parent_id").setType(DBColumn.Type.BIGINT).setDefault(),
                    table.newColumn().setName("reorder").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("report_behaviour").setType(DBColumn.Type.INT).setNotNull(false).setDefault(),
                    table.newColumn().setName("firebase").setType(DBColumn.Type.VARCHAR).setDefault()
            );
            index.create("netuno_table", "group_id");
            index.create("netuno_table", "parent_id");
            sequence.create("netuno_table_id");

            //if (dbManager.executeQuery("select attname from pg_attribute where attrelid = (select oid from pg_class where relname = 'netuno_table') and attname = 'show_lastchange'").size() == 0) {
            //    dbManager.execute("alter table netuno_table add column show_lastchange boolean default false");
            //}


            if (checkExists.column("netuno_design", "displayname")) {
                new DBColumn(this)
                        .renameIfExists("netuno_design", "displayname", "title");
            }
            if (checkExists.column("netuno_design", "notnull")) {
                new DBColumn(this)
                        .renameIfExists("netuno_design", "notnull", "mandatory");
            }
            if (checkExists.column("netuno_design", "primarykey")) {
                new DBColumn(this)
                        .renameIfExists("netuno_design", "primarykey", "unique");
            }

            table.create("netuno_design",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("table_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("name").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("title").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("description").setType(DBColumn.Type.TEXT),
                    table.newColumn().setName("x").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("y").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("type").setType(DBColumn.Type.VARCHAR).setMaxLength(50).setNotNull(true).setDefault(),
                    table.newColumn().setName("unique").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(false),
                    table.newColumn().setName("mandatory").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(false),
                    table.newColumn().setName("width").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("height").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("max").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("min").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("colspan").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("rowspan").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("tdwidth").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("tdheight").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("whenresult").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(true),
                    table.newColumn().setName("whenfilter").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(true),
                    table.newColumn().setName("whenedit").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(true),
                    table.newColumn().setName("whenview").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(true),
                    table.newColumn().setName("whennew").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(true),
                    table.newColumn().setName("whenexport").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(true),
                    table.newColumn().setName("user_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("group_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("view_user_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("view_group_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("edit_user_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("edit_group_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("properties").setType(DBColumn.Type.TEXT).setNotNull(true).setDefault(),
                    table.newColumn().setName("firebase").setType(DBColumn.Type.VARCHAR).setDefault()
            );
            index.create("netuno_design", "table_id");
            sequence.create("netuno_design_id");

            table.create("netuno_group",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("name").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("netuno_group").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("login_allowed").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(true),
                    table.newColumn().setName("active").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(true),
                    table.newColumn().setName("report").setType(DBColumn.Type.TEXT).setNotNull(false).setDefault(),
                    table.newColumn().setName("code").setType(DBColumn.Type.VARCHAR).setNotNull(false).setDefault(),
                    table.newColumn().setName("mail").setType(DBColumn.Type.VARCHAR).setNotNull(false).setDefault(),
                    table.newColumn().setName("config").setType(DBColumn.Type.TEXT).setNotNull(false).setDefault(),
                    table.newColumn().setName("extra").setType(DBColumn.Type.TEXT).setNotNull(false).setDefault()
            );
            sequence.create("netuno_group_id");

            if (checkExists.table("netuno_providers")) {
                table.rename("netuno_providers", "netuno_provider");
                sequence.rename("netuno_providers_id", "netuno_provider_id");
            }

            table.create("netuno_auth_provider",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("name").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("code").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault()
            );
            sequence.create("netuno_auth_provider_id");

            if (checkExists.table("netuno_provider")) {
                table.drop("netuno_provider");
                sequence.drop("netuno_provider");
            }

            if (getBuilder().getAuthProviderByCode("ldap") == null) {
                getBuilder().insertAuthProvider("LDAP", "ldap");
            }

            if (getBuilder().getAuthProviderByCode("google") == null) {
                getBuilder().insertAuthProvider("Google", "google");
            }

            if (getBuilder().getAuthProviderByCode("github") == null) {
                getBuilder().insertAuthProvider("GitHub", "github");
            }

            if (getBuilder().getAuthProviderByCode("discord") == null) {
                getBuilder().insertAuthProvider("Discord", "discord");
	        }

            if (getBuilder().getAuthProviderByCode("microsoft") == null) {
                getBuilder().insertAuthProvider("Microsoft", "microsoft");
            }

            table.create("netuno_user",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("name").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("nonce").setType(DBColumn.Type.VARCHAR).setNotNull(false).setDefault(),
                    table.newColumn().setName("nonce_generator").setType(DBColumn.Type.VARCHAR).setNotNull(false).setDefault(),
                    table.newColumn().setName("group_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("user").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("pass").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("active").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(true),
                    table.newColumn().setName("no_pass").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(false),
                    table.newColumn().setName("report").setType(DBColumn.Type.TEXT).setNotNull(false).setDefault(),
                    table.newColumn().setName("code").setType(DBColumn.Type.VARCHAR).setNotNull(false).setDefault(),
                    table.newColumn().setName("mail").setType(DBColumn.Type.VARCHAR).setNotNull(false).setDefault(),
                    table.newColumn().setName("config").setType(DBColumn.Type.TEXT).setNotNull(false).setDefault(),
                    table.newColumn().setName("extra").setType(DBColumn.Type.TEXT).setNotNull(false).setDefault()
            );
            index.create("netuno_user", "group_id");
            sequence.create("netuno_user_id");

            table.create("netuno_auth_history",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("user_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("moment").setType(DBColumn.Type.TIMESTAMP).setNotNull(true).setDefault(),
                    table.newColumn().setName("ip").setType(DBColumn.Type.VARCHAR).setNotNull(false).setDefault(),
                    table.newColumn().setName("success").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(false),
                    table.newColumn().setName("lock").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(false),
                    table.newColumn().setName("unlock").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(false)
            );
            sequence.create("netuno_auth_history_id");
            index.create("netuno_auth_history", "user_id");
            index.create("netuno_auth_history", "moment");
            index.create("netuno_auth_history", "ip");

            table.create("netuno_auth_provider_user",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("provider_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("user_id").setType(DBColumn.Type.BIGINT).setNotNull(false).setDefault(),
                    table.newColumn().setName("code").setType(DBColumn.Type.VARCHAR).setNotNull(false).setDefault(),
                    table.newColumn().setName("moment").setType(DBColumn.Type.TIMESTAMP).setNotNull(true).setDefault(),
                    table.newColumn().setName("email").setType(DBColumn.Type.VARCHAR).setNotNull(false).setDefault(),
                    table.newColumn().setName("name").setType(DBColumn.Type.VARCHAR).setNotNull(false).setDefault(),
                    table.newColumn().setName("username").setType(DBColumn.Type.VARCHAR).setNotNull(false).setDefault()
            );
            sequence.create("netuno_auth_provider_user_id");
            index.create("netuno_auth_provider_user", "user_id");
            index.create("netuno_auth_provider_user", "provider_id");

            if (checkExists.table("netuno_provider_data")) {
                table.drop("netuno_provider_data");
                sequence.drop("netuno_provider_data_id");
            }

            if (checkExists.table("netuno_provider_user")) {
                table.drop("netuno_provider_user");
                sequence.drop("netuno_provider_user_id");
            }

            table.create("netuno_group_rule",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("group_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("table_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("active").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(true),
                    table.newColumn().setName("rule_read").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("rule_write").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("rule_delete").setType(DBColumn.Type.INT).setNotNull(true).setDefault()
            );
            index.create("netuno_group_rule", "group_id");
            index.create("netuno_group_rule", "table_id");
            sequence.create("netuno_group_rule_id");

            table.create("netuno_user_rule",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("user_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("table_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("active").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(true),
                    table.newColumn().setName("rule_read").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("rule_write").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("rule_delete").setType(DBColumn.Type.INT).setNotNull(true).setDefault()
            );
            index.create("netuno_user_rule", "user_id");
            index.create("netuno_user_rule", "table_id");
            sequence.create("netuno_user_rule_id");

            table.create("netuno_client",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("name").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("token").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("secret").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("active").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(true)
            );
            sequence.create("netuno_client_id");

            table.create("netuno_client_hit",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("client_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("user_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("moment").setType(DBColumn.Type.TIMESTAMP).setNotNull(true).setDefault()
            );
            index.create("netuno_client_hit", "client_id");
            index.create("netuno_client_hit", "user_id");
            sequence.create("netuno_client_hit_id");

            table.create("netuno_log",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("user_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("group_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("moment").setType(DBColumn.Type.TIMESTAMP).setNotNull(true).setDefault(),
                    table.newColumn().setName("action").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("table_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("item_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("data").setType(DBColumn.Type.TEXT).setNotNull(true).setDefault()
            );
            index.create("netuno_log", "user_id");
            index.create("netuno_log", "group_id");
            index.create("netuno_log", "table_id");
            index.create("netuno_log", "item_id");
            sequence.create("netuno_log_id");

            /*
            table.create("netuno_jwt_app",
                    table.newColumn().setName("id").setType(Column.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(Column.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("name").setType(Column.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("key").setType(Column.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("secret").setType(Column.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("callback_url").setType(Column.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("return_url").setType(Column.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("created").setType(Column.Type.TIMESTAMP).setNotNull(true).setDefault(true),
                    table.newColumn().setName("active").setType(Column.Type.BOOLEAN).setNotNull(true).setDefault(true)
            );
            sequence.create("netuno_jwt_app_id");

            table.create("netuno_jwt_app_code",
                    table.newColumn().setName("id").setType(Column.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(Column.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("app_id").setType(Column.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("code").setType(Column.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("created").setType(Column.Type.TIMESTAMP).setNotNull(true).setDefault(true),
                    table.newColumn().setName("active").setType(Column.Type.BOOLEAN).setNotNull(true).setDefault(true)
            );
            sequence.create("netuno_jwt_app_code_id");

            table.create("netuno_jwt_web_origin",
                    table.newColumn().setName("id").setType(Column.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(Column.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("app_id").setType(Column.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("url").setType(Column.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("created").setType(Column.Type.TIMESTAMP).setNotNull(true).setDefault(true),
                    table.newColumn().setName("active").setType(Column.Type.BOOLEAN).setNotNull(true).setDefault(true)
            );
            sequence.create("netuno_jwt_web_origin_id");
            */

            table.create("netuno_auth_jwt_token",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    //table.newColumn().setName("app_id").setType(Column.Type.INT).setNotNull(true).setDefault(),
                    //table.newColumn().setName("web_origin_id").setType(Column.Type.INT).setDefault(),
                    table.newColumn().setName("user_id").setType(DBColumn.Type.BIGINT).setDefault(),
                    table.newColumn().setName("short_token").setType(DBColumn.Type.VARCHAR).setNotNull(true).setMaxLength(250).setDefault(),
                    table.newColumn().setName("access_token").setType(DBColumn.Type.TEXT).setNotNull(true).setDefault(),
                    table.newColumn().setName("refresh_token").setType(DBColumn.Type.TEXT).setDefault(),
                    table.newColumn().setName("created").setType(DBColumn.Type.TIMESTAMP).setNotNull(true).setDefault(true),
                    table.newColumn().setName("access_expires").setType(DBColumn.Type.TIMESTAMP).setNotNull(true).setDefault(true),
                    table.newColumn().setName("refresh_expires").setType(DBColumn.Type.TIMESTAMP).setNotNull(true).setDefault(true),
                    table.newColumn().setName("active").setType(DBColumn.Type.BOOLEAN).setNotNull(true).setDefault(true)
            );
            sequence.create("netuno_auth_jwt_token_id");

            table.create("netuno_query_history",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("db").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("moment").setType(DBColumn.Type.TIMESTAMP).setNotNull(true).setDefault(),
                    table.newColumn().setName("command").setType(DBColumn.Type.TEXT).setNotNull(true).setDefault(),
                    table.newColumn().setName("count").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("time").setType(DBColumn.Type.INT).setNotNull(true).setDefault()
            );
            sequence.create("netuno_query_history_id");

            table.create("netuno_query_stored",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("name").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault(),
                    table.newColumn().setName("moment").setType(DBColumn.Type.TIMESTAMP).setNotNull(true).setDefault(),
                    table.newColumn().setName("command").setType(DBColumn.Type.TEXT).setNotNull(true).setDefault()
            );
            sequence.create("netuno_query_stored_id");

            table.create("netuno_statistic_type",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("code").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault()
            );
            sequence.create("netuno_statistic_type_id");

            table.create("netuno_statistic_moment",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("type_id").setType(DBColumn.Type.INT).setNotNull(true).setDefault(),
                    table.newColumn().setName("moment").setType(DBColumn.Type.TIMESTAMP).setNotNull(true).setDefault(),
                    table.newColumn().setName("count").setType(DBColumn.Type.INT).setNotNull(true).setDefault()
            );
            index.create("netuno_statistic_moment", "type_id");
            sequence.create("netuno_statistic_moment_id");

            table.create("netuno_statistic_average_type",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("code").setType(DBColumn.Type.VARCHAR).setNotNull(true).setDefault()
            );
            sequence.create("netuno_statistic_average_type_id");

            table.create("netuno_statistic_average",
                    table.newColumn().setName("id").setType(DBColumn.Type.BIGINT).setPrimaryKey(true),
                    table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault(),
                    table.newColumn().setName("type_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("average_type_id").setType(DBColumn.Type.BIGINT).setNotNull(true).setDefault(),
                    table.newColumn().setName("moment").setType(DBColumn.Type.TIMESTAMP).setNotNull(true).setDefault(),
                    table.newColumn().setName("average").setType(DBColumn.Type.INT).setNotNull(true).setDefault()
            );
            index.create("netuno_statistic_average", "type_id");
            sequence.create("netuno_statistic_average_id");

            getBuilder().createApp(
                    new Values()
                            .set("name", getProteu().getConfig().getString("_app"))
            );
            
            Values groupDev = getBuilder().getGroupByNetuno("-2");
            if (groupDev == null) {
                long groupDevId = getBuilder().insertGroup("Developer", "-2", "1", "", "", "1");
                groupDev = new Values().set("id", groupDevId);
            }
            if (getBuilder().getUser("dev") == null) {
                getBuilder().insertUser("Developer", "dev", Config.getPasswordBuilder(getProteu()).getCryptPassword(getProteu(), getHili(), "dev", "dev"), getBuilder().booleanFalse(), "", "", groupDev.getString("id"), getBuilder().booleanTrue());
            }
            Values groupAdmin = getBuilder().getGroupByNetuno("-1");
            if (groupAdmin == null) {
                long groupAdminId = getBuilder().insertGroup("Administrator", "-1", "1", "", "", "1");
                groupAdmin = new Values().set("id", groupAdminId);
            }
            if (getBuilder().getUser("admin") == null) {
                getBuilder().insertUser("Administrator", "admin", Config.getPasswordBuilder(getProteu()).getCryptPassword(getProteu(), getHili(), "admin", "admin"), getBuilder().booleanFalse(), "", "", groupAdmin.getString("id"), getBuilder().booleanTrue());
            }
            if (checkExists.column("netuno_design", "search")) {
                getExecutor().execute(
                        "alter table netuno_design add column whenresult boolean default true;" +
                        "alter table netuno_design add column whenfilter boolean default true;" +
                        "alter table netuno_design add column whenedit boolean default true;" +
                        "alter table netuno_design add column whenview boolean default true;" +
                        "alter table netuno_design add column whennew boolean default true;" +
                        "update netuno_design set whenresult = false, whenfilter = false where search = false;" +
                        "alter table netuno_design drop column search;");
            }
            getExecutor().execute("update netuno_design set type = 'user' where type = 'tritaouser'");
            getExecutor().execute("update netuno_design set type = 'group' where type = 'tritaogroup'");
            getExecutor().execute("update netuno_design set type = 'integer' where type = 'textnum'");
            getExecutor().execute("update netuno_design set type = 'decimal' where type = 'textfloat'");
            if (!checkExists.column("netuno_table", "show_id")) {
                table.create(
                        "netuno_table",
                        table.newColumn().setName("show_id").setType(DBColumn.Type.BOOLEAN).setDefault(true)
                );
            }
            if (!checkExists.column("netuno_table", "reorder")) {
                table.create(
                        "netuno_table",
                        table.newColumn().setName("reorder").setType(DBColumn.Type.INT).setNotNull(true).setDefault()
                );
            }
            if (!checkExists.column("netuno_table", "description")) {
                table.create(
                        "netuno_table",
                        table.newColumn().setName("description").setType(DBColumn.Type.TEXT)
                );
            }
            if (!checkExists.column("netuno_design", "description")) {
                table.create(
                        "netuno_design",
                        table.newColumn().setName("description").setType(DBColumn.Type.TEXT)
                );
            }
            if (!checkExists.column("netuno_group", "login_allowed")) {
                table.create(
                        "netuno_group",
                        table.newColumn().setName("login_allowed").setType(DBColumn.Type.BOOLEAN).setDefault(true)
                );
            }
            List<Values> formTables = getExecutor().query("select * from netuno_table where report = "+ getBuilder().booleanFalse());
            for (Values formTable : formTables) {
                if (!checkExists.column(formTable.getString("name"), "uid")) {
                    table.create(
                            formTable.getString("name"),
                            table.newColumn().setName("uid").setType(DBColumn.Type.UUID).setNotNull(true).setDefault()
                    );
                }
            }
        } catch (Throwable e) {
            if (isPostgreSQL() && e.getMessage() != null && e.getMessage().contains("ERROR: function uuid_generate_v4() does not exist")) {
                throw new DBError("\n"
                        + "# "+ EmojiParser.parseToUnicode(":skull_crossbones:") +" Setting up " + Config.getDBKey(getProteu(), getKey()) +" fails because the uuid_generate_v4() does not exists!\n\n"
                        +"\tPlease execute this command below in your database before start the Netuno Server:\n\n"
                        +"\tCREATE EXTENSION IF NOT EXISTS \"uuid-ossp\";\n")
                        .setLogFatal(true);
            } else {
                throw new DBError(e).setLogFatal("Setting up " + Config.getDBKey(getProteu(), getKey()));
            }
        }
    }
}
