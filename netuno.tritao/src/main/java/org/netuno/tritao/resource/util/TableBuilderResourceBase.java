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

package org.netuno.tritao.resource.util;

import org.apache.logging.log4j.LogManager;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.ResourceBase;

import java.util.List;

/**
 * Table Builder useful to manage forms and reports - Resource Base
 * @author Eduardo Fonseca Velasques - @eduveks
 */
public class TableBuilderResourceBase extends ResourceBase {
    private static org.apache.logging.log4j.Logger logger = LogManager.getLogger(TableBuilderResourceBase.class);

    protected boolean report = false;

    public TableBuilderResourceBase(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

    protected boolean isReport() {
        return report;
    }

    protected TableBuilderResourceBase setReport(boolean report) {
        this.report = report;
        return this;
    }

    public Values get(String nameOrUid) {
        if (nameOrUid.contains("-")) {
            return get(new Values().set("uid", nameOrUid));
        }
        return get(new Values().set("name", nameOrUid));
    }

    public Values get(int id) {
        return get(new Values().set("id", id));
    }

    public Values get(Values data) {
        return CoreData.getTable(getProteu(), isReport(), data);
    }

    public List<Values> all() {
        return CoreData.getAllTables(getProteu(), isReport());
    }

    public boolean create(Values data) {
        return CoreData.createTable(getProteu(), isReport(), data);
    }

    public boolean createIfNotExists(Values data) {
        return CoreData.createTableIfNotExists(getProteu(), isReport(), data);
    }

    public boolean sync(Values data) {
        return CoreData.syncTable(getProteu(), isReport(), data);
    }

    public boolean dropIfExists(int id) {
        return CoreData.dropTableIfExists(getProteu(), isReport(), Values.newMap().set("id", id));
    }

    public boolean dropIfExists(String nameOrUid) {
        if (nameOrUid.contains("-")) {
            return CoreData.dropTableIfExists(getProteu(), isReport(), Values.newMap().set("uid", nameOrUid));
        }
        return CoreData.dropTableIfExists(getProteu(), isReport(), Values.newMap().set("name", nameOrUid));
    }

    public List<Values> getAllComponents(int formId) {
        return CoreData.getAllComponents(getProteu(), isReport(), formId);
    }

    public List<Values> getAllComponents(String formNameOrUid) {
        Values formData = get(formNameOrUid);
        if (formData != null) {
            return getAllComponents(formData.getInt("id"));
        }
        return null;
    }

    public Values getComponent(int formId, String nameOrUid) {
        if (nameOrUid.contains("-")) {
            return getComponent(formId, new Values().set("uid", nameOrUid));
        }
        return getComponent(formId, new Values().set("name", nameOrUid));
    }

    public Values getComponent(String formNameOrUid, String nameOrUid) {
        if (nameOrUid.contains("-")) {
            return getComponent(formNameOrUid, new Values().set("uid", nameOrUid));
        }
        return getComponent(formNameOrUid, new Values().set("name", nameOrUid));
    }

    public Values getComponent(int formId, int id) {
        return getComponent(formId, new Values().set("id", id));
    }

    public Values getComponent(String formNameOrUid, int id) {
        return getComponent(formNameOrUid, new Values().set("id", id));
    }

    public Values getComponent(int formId, Values data) {
        return CoreData.getComponent(getProteu(), isReport(), formId, data);
    }

    public Values getComponent(String formNameOrUid, Values data) {
        Values formData = get(formNameOrUid);
        if (formData != null) {
            return getComponent(formData.getInt("id"), data);
        }
        return null;
    }

    public boolean createComponent(int formId, Values data) {
        return CoreData.createComponent(getProteu(), isReport(), formId, data);
    }

    public boolean createComponent(String formNameOrUid, Values data) {
        Values formData = get(formNameOrUid);
        if (formData != null) {
            return createComponent(formData.getInt("id"), data);
        }
        return false;
    }

    public boolean createComponentIfNotExists(int formId, Values data) {
        if (getProteu().getConfig().getValues("_setup:cleanup:fields", Values.newList()).contains(formId +"~"+ data.getString("name"))) {
            return false;
        }
        if (data.getString("type").equalsIgnoreCase("textnum")) {
            data.set("type", "integer");
        } else if (data.getString("type").equalsIgnoreCase("textfloat")) {
            data.set("type", "decimal");
        }
        return CoreData.createComponentIfNotExists(getProteu(), isReport(), formId, data);
    }

    public boolean createComponentIfNotExists(String formNameOrUid, Values data) {
        Values formData = get(formNameOrUid);
        if (formData == null) {
            return false;
        }
        return createComponentIfNotExists(formData.getInt("id"), data);
    }

    public Values getField(int formId, String nameOrUid) {
        if (nameOrUid.contains("-")) {
            return getField(formId, new Values().set("uid", nameOrUid));
        }
        return getField(formId, new Values().set("name", nameOrUid));
    }

    public Values getField(String formNameOrUid, String nameOrUid) {
        if (nameOrUid.contains("-")) {
            return getField(formNameOrUid, new Values().set("uid", nameOrUid));
        }
        return getField(formNameOrUid, new Values().set("name", nameOrUid));
    }

    public Values getField(int formId, int id) {
        return getField(formId, new Values().set("id", id));
    }

    public Values getField(String formNameOrUid, int id) {
        return getField(formNameOrUid, new Values().set("id", id));
    }

    public Values getField(int formId, Values data) {
        return CoreData.getField(getProteu(), isReport(), formId, data);
    }

    public Values getField(String formNameOrUid, Values data) {
        Values formData = get(formNameOrUid);
        if (formData != null) {
            return getField(formData.getInt("id"), data);
        }
        return null;
    }

    public boolean createField(int formId, Values data) {
        return CoreData.createField(getProteu(), isReport(), formId, data);
    }

    public boolean createField(String formNameOrUid, Values data) {
        Values formData = get(formNameOrUid);
        if (formData != null) {
            return createField(formData.getInt("id"), data);
        }
        return false;
    }

    public boolean createFieldIfNotExists(int formId, Values data) {
        if (getProteu().getConfig().getValues("_setup:cleanup:fields", Values.newList()).contains(formId +"~"+ data.getString("name"))) {
            return false;
        }
        if (data.getString("type").equalsIgnoreCase("textnum")) {
            data.set("type", "integer");
        } else if (data.getString("type").equalsIgnoreCase("textfloat")) {
            data.set("type", "decimal");
        }
        return CoreData.createFieldIfNotExists(getProteu(), isReport(), formId, data);
    }

    public boolean createFieldIfNotExists(String formNameOrUid, Values data) {
        Values formData = get(formNameOrUid);
        if (formData == null) {
            return false;
        }
        return createFieldIfNotExists(formData.getInt("id"), data);
    }

    public boolean syncField(int tableId, Values data) {
        if (data.getString("type").equalsIgnoreCase("textnum")) {
            data.set("type", "integer");
        } else if (data.getString("type").equalsIgnoreCase("textfloat")) {
            data.set("type", "decimal");
        }
        return CoreData.syncField(getProteu(), isReport(), tableId, data);
    }

    public boolean syncField(String formNameOrUid, Values data) {
        Values formData = get(formNameOrUid);
        if (formData == null) {
            return false;
        }
        return syncField(formData.getInt("id"), data);
    }

    public boolean dropFieldIfExists(int formId, int fieldId) {
        Values data = getComponent(formId, fieldId);
        return dropFieldIfExists(data);
    }

    public boolean dropFieldIfExists(int formId, String fieldNameOrUid) {
        Values data = getComponent(formId, fieldNameOrUid);
        return dropFieldIfExists(data);
    }

    public boolean dropFieldIfExists(String formNameOrUid, int fieldId) {
        Values data = getComponent(formNameOrUid, fieldId);
        return dropFieldIfExists(data);
    }

    public boolean dropFieldIfExists(String formNameOrUid, String fieldNameOrUid) {
        Values data = getComponent(formNameOrUid, fieldNameOrUid);
        return dropFieldIfExists(data);
    }

    public boolean dropFieldIfExists(Values fieldData) {
        if (fieldData != null) {
            return CoreData.dropField(getProteu(), isReport(), fieldData.getLong("table_id"), fieldData);
        }
        return false;
    }

    public List<String> mandatoryFields(int formId) {
        Values formData = get(formId);
        if (formData == null) {
            return null;
        }
        return CoreData.mandatoryFields(getProteu(), formData.getString("name"));
    }

    public List<String> mandatoryFields(String formNameOrUid) {
        Values formData = get(formNameOrUid);
        if (formData == null) {
            return null;
        }
        return CoreData.mandatoryFields(getProteu(), formData.getString("name"));
    }
}
