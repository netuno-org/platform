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

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.SourceCodeDoc;
import org.netuno.library.doc.SourceCodeTypeDoc;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.DB;
import org.netuno.psamata.Values;
import org.netuno.tritao.db.builder.BuilderBase;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.db.Builder;
import org.netuno.tritao.db.DBError;

/**
 * Database Column Management
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@LibraryDoc(translations = {
        @LibraryTranslationDoc(
                language=LanguageDoc.PT,
                title = "Column",
                introduction = "Realiza a manipulação de colunas em base de dados.",
                howToUse = {
                        @SourceCodeDoc(
                                type = SourceCodeTypeDoc.JavaScript,
                                code = "if (!_db.checkExists().column(\"client\", \"description\")) {\n"
                                + "    _db.column().rename(\n"
                                + "        \"client\", // Tabela\n"
                                + "        \"description\", // Nome Antigo\n"
                                + "        \"name\" // Novo Nome\n"
                                + "    );\n"
                                + "}"
                        )
                }
        )
})
public class Column extends ManagerBase {

    public enum Type {
        INT,
        BIGINT,
        FLOAT,
        DECIMAL,
        UUID,
        VARCHAR,
        BOOLEAN,
        TEXT,
        TIMESTAMP,
        DATE,
        TIME;

        private Builder builder;

        private boolean primaryKey = false;

        public Builder getBuilder() {
            return builder;
        }

        public Type setBuilder(Builder builder) {
            this.builder = builder;
            return this;
        }
        
        public static Type valueFrom(String name) {
        	for(Type t : Type.values()) { 
                if (t.name().equalsIgnoreCase(name)) {
                	return t;
                }
            }
        	return null;
        }

        public boolean isPrimaryKey() {
            return primaryKey;
        }

        public Type setPrimaryKey(boolean primaryKey) {
            this.primaryKey = primaryKey;
            return this;
        }

        @Override
        public String toString() {
            if (isH2(builder)) {
                if (this == Type.FLOAT) {
                    return "real";
                } else if (this == Type.DECIMAL) {
                    return "numeric";
                } else if (this == Type.VARCHAR) {
                    return "varchar";
                }
            } else if (isPostgreSQL(builder) || isDuckDB(builder)) {
                if (this == Type.FLOAT) {
                    return "real";
                }
            } else if (isMSSQL(builder)) {
                if (this == Type.UUID) {
                    return "uniqueidentifier";
                }
                if (this == Type.BOOLEAN) {
                    return "bit";
                }
                if (this == Type.TIMESTAMP) {
                    return "datetime";
                }
                if (this == Type.FLOAT) {
                    return "real";
                }
            } else if (isMariaDB(builder)) {
                if (this == Type.UUID) {
                    return "char";
                }
            } else if (isClickHouse(builder)) {
                if (this == Type.BOOLEAN) {
                    return "Bool";
                }
                if (this == Type.TIMESTAMP) {
                    return "DateTime";
                }
                if (this == Type.DATE) {
                    return "Date";
                }
                if (this == Type.TIME) {
                    return "Time";
                }
                if (this == Type.FLOAT) {
                    return "Float32";
                }
                if (this == Type.INT) {
                    if (isPrimaryKey()) {
                        return "UInt32";
                    }
                    return "Int32";
                }
                if (this == Type.BIGINT) {
                    return "Int64";
                }
                if (this == Type.UUID) {
                    return "UUID";
                }
                if (this == Type.VARCHAR || this == Type.TEXT) {
                    return "String";
                }
            } else if (isOracle(builder)) {
                if (this == Type.UUID) {
                    return "varchar2(36)";
                }
                if (this == Type.TEXT) {
                    return "clob";
                }
                if (this == Type.BIGINT) {
                    return "number(19)";
                }
                if (this == Type.FLOAT) {
                    return "binary_float";
                }
                if (this == Type.TIME) {
                    return "timestamp";
                }
            }
            return super.toString().toLowerCase();
        }
    }

    protected String tableName;
    protected String name;
    protected Type type;
    protected boolean primaryKey;
    protected boolean notNull;
    protected int maxLength = 0;
    protected int precision = 0;
    protected int scale = 0;
    protected String _default;

    public Column(BuilderBase base) {
        super(base);
    }

    public Column(Proteu proteu, Hili hili, String key) {
        super(proteu, hili, key);
    }

    public String getTableName() {
        return tableName;
    }

    public Column setTableName(String tableName) {
        this.tableName = tableName;
        return this;
    }

    public String getName() {
        return name;
    }

    public Column setName(String name) {
        try {
            this.name = DB.sqlInjectionRawName(name);
        } catch (Exception e) {
            throw new DBError(e).setLogFatal("Setting column name "+ name +".");
        }
        return this;
    }

    public Type getType() {
        type.setPrimaryKey(isPrimaryKey());
        return type;
    }
    
    public Column setType(String typeName) {
    	return setType(Type.valueFrom(typeName));
    }

    public Column setType(Type type) {
        this.type = type;
        this.type.setBuilder(this.getBuilder());
        this.type.setPrimaryKey(isPrimaryKey());
        if (getType() == Type.VARCHAR) {
            maxLength = 250;
        }
        if (isMariaDB() && getType() == Type.UUID) {
            maxLength = 36;
        }
        if (getType() == Type.INT) {
            precision = 9;
        }
        if (getType() == Type.BIGINT) {
            precision = 18;
        }
        if (getType() == Type.FLOAT) {
            if (isMariaDB()) {
                precision = 15;
                scale = 6;
            }
        }
        if (getType() == Type.DECIMAL) {
            precision = 30;
            scale = 14;
        }
        return this;
    }

    public boolean isPrimaryKey() {
        return primaryKey;
    }

    public Column setPrimaryKey(boolean primaryKey) {
        this.primaryKey = primaryKey;
        if (getType() != null) {
            getType().setPrimaryKey(isPrimaryKey());
        }
        return this;
    }

    public boolean isNotNull() {
        return notNull;
    }

    public Column setNotNull(boolean notNull) {
        this.notNull = notNull;
        return this;
    }

    public int getMaxLength() {
        return maxLength;
    }

    public Column setMaxLength(int maxLength) {
        this.maxLength = maxLength;
        return this;
    }

    public int getScale() {
        return scale;
    }

    public Column setScale(int scale) {
        this.scale = scale;
        return this;
    }

    public int getPrecision() {
        return precision;
    }

    public Column setPrecision(int precision) {
        this.precision = precision;
        return this;
    }

    public String getDefault() {
        return _default;
    }

    public Column setDefault() {
        if (getType() == Type.INT) {
            this.setDefault(0);
        } else if (getType() == Type.BIGINT) {
            this.setDefault(0L);
        } else if (getType() == Type.FLOAT) {
            this.setDefault(0F);
        } else if (getType() == Type.DECIMAL) {
            this.setDefault(0D);
        } else if (getType() == Type.VARCHAR || getType() == Type.TEXT) {
            this.setDefault("");
        } else if (getType() == Type.BOOLEAN) {
            this.setDefault(false);
        } else if (getType() == Type.UUID) {
            this.setDefaultAsNewUUID();
        } else if (getType() == Type.TIMESTAMP) {
            this.setDefaultAsCurrentTimeStamp();
        } else if (getType() == Type.DATE) {
            this.setDefaultAsCurrentDate();
        } else if (getType() == Type.TIME) {
            this.setDefaultAsCurrentTime();
        } else {
            throw new DBError("Default is not supported or type was not defined yet.")
                    .setLogFatal(true);
        }
        return this;
    }

    public Column setDefault(int _default) {
        if (getType() == Type.INT) {
            this._default = Integer.toString(_default);
        } else if (getType() == Type.DECIMAL) {
            this._default = Double.toString(_default);
        } else {
            throw new DBError("Invalid type.").setLogFatal("Setting column default.");
        }
        return this;
    }

    public Column setDefault(long _default) {
        if (getType() == Type.INT) {
            this._default = Integer.toString((int)_default);
        } else if (getType() == Type.BIGINT) {
            this._default = Long.toString(_default);
        } else if (getType() == Type.FLOAT) {
            this._default = Float.toString(_default);
        } else if (getType() == Type.DECIMAL) {
            this._default = Double.toString(_default);
        } else {
            throw new DBError("Invalid type.").setLogFatal("Setting column default.");
        }
        return this;
    }

    public Column setDefault(float _default) {
        if (getType() == Type.INT) {
            this._default = Integer.toString((int)_default);
        } else if (getType() == Type.BIGINT) {
            this._default = Long.toString((long)_default);
        } else if (getType() == Type.FLOAT) {
            this._default = Float.toString(_default);
        } else if (getType() == Type.DECIMAL) {
            this._default = Double.toString(_default);
        } else {
            throw new DBError("Invalid type.").setLogFatal("Setting column default.");
        }
        return this;
    }

    public Column setDefault(double _default) {
        if (getType() == Type.INT) {
            this._default = Integer.toString((int)_default);
        } else if (getType() == Type.BIGINT) {
            this._default = Long.toString((long)_default);
        } else if (getType() == Type.FLOAT) {
            this._default = Float.toString((float)_default);
        } else if (getType() == Type.DECIMAL) {
            this._default = Double.toString(_default);
        } else {
            throw new DBError("Invalid type.").setLogFatal("Setting column default.");
        }
        return this;
    }

    public Column setDefault(String _default) {
        if (getType() == Type.VARCHAR || getType() == Type.TEXT) {
            if (isH2() || isPostgreSQL() || isDuckDB() || isOracle()) {
                this._default = "'"+ DB.sqlInjection(_default) +"'";
            }
        } else {
            throw new DBError("Invalid type.").setLogFatal("Setting column default.");
        }
        return this;
    }

    public Column setDefault(boolean _default) {
        if (getType() == Type.BOOLEAN) {
            this._default = _default ? getBuilder().booleanTrue() : getBuilder().booleanFalse();
        } else if (getType() == Type.TIMESTAMP) {
            this._default = _default ? getBuilder().getCurrentTimeStampFunction() : "";
        } else {
            throw new DBError("Invalid type.").setLogFatal("Setting column default.");
        }
        return this;
    }

    public Column setDefaultAsNewUUID() {
        if (getType() == Type.UUID) {
            if (isMariaDB()) {
                this._default = "null";
            } else {
                this._default = getBuilder().getUUIDFunction();
            }
        } else {
            throw new DBError("Invalid type.").setLogFatal("Setting column default as UUID.");
        }
        return this;
    }

    public Column setDefaultAsCurrentTimeStamp() {
        if (getType() == Type.TIMESTAMP) {
            this._default = getBuilder().getCurrentTimeStampFunction();
        } else {
            throw new DBError("Invalid type.").setLogFatal("Setting current timestamp.");
        }
        return this;
    }

    public Column setDefaultAsCurrentDate() {
        if (getType() == Type.DATE) {
            if (isMariaDB()) {
                this._default = "";
            } else {
                this._default = getBuilder().getCurrentDateFunction();
            }
        } else {
            throw new DBError("Invalid type.").setLogFatal("Setting current date.");
        }
        return this;
    }

    public Column setDefaultAsCurrentTime() {
        if (getType() == Type.TIME) {
            if (isMariaDB()) {
                this._default = "";
            } else {
                this._default = getBuilder().getCurrentTimeFunction();
            }
        } else {
            throw new DBError("Invalid type.").setLogFatal("Setting current time.");
        }
        return this;
    }

    public String toString() {
        return getBuilder().escape(getName())
                +" "+ toTypeDefinition()
                +" "+ toPrimaryKeyDefinition()
                +" "+ toDefaultDefinition();
    }

    public String toTypeDefinition() {
    	if (getType() == Type.DECIMAL || getType() == Type.FLOAT) {
            return getType() + (getPrecision() > 0 ? "("+ getPrecision() +
                    (getScale() > 0 ? ", "+ getScale() : "")
                    +")" : "");
    	}
        return getType() + (
                getMaxLength() > 0 ? "("+ getMaxLength() +")" : ""
        );
    }

    public String toPrimaryKeyDefinition() {
        if (isMariaDB()) {
            return isPrimaryKey() && getType() == Type.INT ? "auto_increment" : "";
        }
        if (isClickHouse()) {
            return isPrimaryKey() && getType() == Type.INT ? "default generateSerialID('"+ getDatabaseName() +"."+ getTableName() +"."+ getName() +"')" : "";
        }
        return isPrimaryKey() ? "primary key"+ (isMSSQL() && getType() == Type.INT ? " identity" : "") : "";
    }

    public String toDefaultDefinition() {
        return getDefault() != null && !getDefault().isEmpty() ? "default "+ getDefault() : "";
    }

    public Column changeType(String table) {
        try {
            if (isMariaDB() || isClickHouse()) {
                getExecutor().execute("alter table " + getBuilder().escape(DB.sqlInjectionRawName(table)) + " modify column " + getBuilder().escape(DB.sqlInjectionRawName(getName())) + " " + toTypeDefinition() + " " + toDefaultDefinition() + ";");
            } else if (isMSSQL()) {
                getExecutor().execute("alter table " + getBuilder().escape(DB.sqlInjectionRawName(table)) + " alter column " + getBuilder().escape(DB.sqlInjectionRawName(getName())) + " " + toTypeDefinition() + " " + toDefaultDefinition() + ";");
            } else if (isOracle()) {
                getExecutor().execute("alter table " + getBuilder().escape(DB.sqlInjectionRawName(table)) + " modify (" + getBuilder().escape(DB.sqlInjectionRawName(getName())) + " " + toTypeDefinition() + " " + toDefaultDefinition() + ")");
            } else if (isPostgreSQL() || isDuckDB()) {
                //getManager().execute("alter table " + getBuilder().escape(DB.sqlInjectionRawName(table)) + " alter column " + getBuilder().escape(DB.sqlInjectionRawName(getName())) + " drop default;");
                getExecutor().execute("alter table " + getBuilder().escape(DB.sqlInjectionRawName(table)) + " alter column " + getBuilder().escape(DB.sqlInjectionRawName(getName())) + " type " + toTypeDefinition()
                 + " using " + getBuilder().escape(DB.sqlInjectionRawName(getName())) + "::" + toTypeDefinition() + ";");
                String defaultDefinition = toDefaultDefinition();
                if (!defaultDefinition.isEmpty()) {
                    getExecutor().execute("alter table " + getBuilder().escape(DB.sqlInjectionRawName(table)) + " alter column " + getBuilder().escape(DB.sqlInjectionRawName(getName())) + " set " + toDefaultDefinition() + ";");
                }
            } else {
                getExecutor().execute("alter table " + getBuilder().escape(DB.sqlInjectionRawName(table)) + " alter column " + getBuilder().escape(DB.sqlInjectionRawName(getName())) + " type " + toTypeDefinition() + ";");
                getExecutor().execute("alter table " + getBuilder().escape(DB.sqlInjectionRawName(table)) + " alter column " + getBuilder().escape(DB.sqlInjectionRawName(getName())) + " set " + toDefaultDefinition() + ";");
            }
        } catch (Exception e) {
            throw new DBError(e).setLogFatal("Changing column type on "+ table +"."+ getName());
        }
        return this;
    }

    public Column rename(String table, String oldName, String newName) {
        try {
            String oldRawSQLName = DB.sqlInjectionRawName(oldName);
            String newRawSQLName = DB.sqlInjectionRawName(newName);
            if (!new CheckExists(this).column(table, newRawSQLName)) {
                DBVersion version = new DBVersion(this);
                if (isH2()) {
                    getExecutor().execute("alter table " + getBuilder().escape(DB.sqlInjectionRawName(table)) + " alter column " + getBuilder().escape(oldRawSQLName) + " rename to " + getBuilder().escape(newRawSQLName) + "");
                } else if (isPostgreSQL() || (isMariaDB() && version.getVersion() > 10.5) || isDuckDB() || isClickHouse() || isOracle()) {
                    getExecutor().execute("alter table " + getBuilder().escape(DB.sqlInjectionRawName(table)) + " rename column " + getBuilder().escape(oldRawSQLName) + " to " + getBuilder().escape(newRawSQLName) + "");
                } else if (isMSSQL()) {
                	getExecutor().execute("exec sp_rename '" + DB.sqlInjectionRawName(table) + "." + oldRawSQLName + "', '" + newRawSQLName + "', 'COLUMN'");
                } else if (isMariaDB() && version.getVersion() <= 10.5) {
                    Values dbColumnInfo = getExecutor().queryFirst("SELECT DATA_TYPE, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = '"+ DB.sqlInjectionRawName(table) +"' AND COLUMN_NAME = '"+ oldRawSQLName +"'");
                    String columnDefault = "";
                    if (dbColumnInfo.get("COLUMN_DEFAULT") != null && !dbColumnInfo.getString("COLUMN_DEFAULT").equalsIgnoreCase("NULL")) {
                        columnDefault = " default ";
                        columnDefault += switch (dbColumnInfo.getString("DATA_TYPE").toLowerCase()) {
                            case "varchar", "text" -> "'"+ dbColumnInfo.getString("COLUMN_DEFAULT") +"'";
                            default -> dbColumnInfo.getString("COLUMN_DEFAULT");
                        };
                    }
                    getExecutor().execute("alter table " + getBuilder().escape(DB.sqlInjectionRawName(table))
                            + " change column " + getBuilder().escape(oldRawSQLName)
                            + " " + getBuilder().escape(newRawSQLName)
                            + " " + dbColumnInfo.getString("COLUMN_TYPE")
                            + " " + (dbColumnInfo.getBoolean("IS_NULLABLE") ? "" : "NOT NULL")
                            + " " + columnDefault
                    );
                }
            }
        } catch (Exception e) {
            throw new DBError(e).setLogFatal("Renaming column name from "+ oldName +" to "+ newName +" on table "+ table +".");
        }
        return this;
    }

    public Column renameIfExists(String table, String oldName, String newName) {
        try {
            if (new CheckExists(this).column(table, oldName)) {
                rename(table, oldName, newName);
            }
        } catch (Exception e) {
            throw new DBError(e).setLogFatal("Renaming column name from "+ oldName +" to "+ newName +" on table "+ table +".");
        }
        return this;
    }

    public Column drop(String table, String column) {
        try {
            if (new CheckExists(this).column(table, column)) {
                getExecutor().execute("alter table "+ getBuilder().escape(DB.sqlInjectionRawName(table)) +" drop column "+ getBuilder().escape(DB.sqlInjectionRawName(column)) + ";");
            }
        } catch (Exception e) {
            throw new DBError(e).setLogFatal("Dropping column "+ table +"."+ column +".");
        }
        return this;
    }
}
