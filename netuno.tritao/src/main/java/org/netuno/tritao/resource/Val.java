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

import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.util.ResourceException;

import java.util.List;
import java.util.Map;

/**
 * Values - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "val")
@LibraryDoc(
        title = "Val",
        introduction = "Resource to interact with lists or maps with keys and values (dictionaries).\n\n" +
                "Allows the storage of data that can be represented as a list or as a data map (dictionary).\n\n" +
                "Once initialized as one of these structures, that is, as a list or as a map, it can no longer be used as another.",
        howToUse = @SourceCodeDoc(
                code = "const dataMap = _val.map()\n"
                        + "    .set('id', 1)\n"
                        + "    .set('name', 'Netuno')\n"
                        + "    .set('site', 'www.netuno.org')\n"
                        + "    .set('active', 'true')\n"
                        + "const idAsString = dataMap.getString('id')\n"
                        + "const name = dataMap['name']\n"
                        + "const site = dataMap['site']\n"
                        + "const active = dataMap.getBoolean('active')\n"
                        + "\n"
                        + "const dataList = _val.list()\n"
                        + "    .add('Line 1')\n"
                        + "    .push('Line 2')\n"
                        + "    .add('Line 3')\n"
                        + "for (const line of dataList) {\n"
                        + "    _log.info(line)\n"
                        + "}"
        )
)
public class Val extends ResourceBase {

    public Val(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

    @MethodDoc(
            description = "Initializes values in a generic way, the first data to be assigned will define whether it will be list or map.",
            returnDescription = "The new generic values object."
    )
    public Values init() {
        return new Values();
    }

    @MethodDoc(
            description = "Initializes values in a generic way, the first data to be assigned will define whether it will be list or map.",
            parameters = @ParameterDoc(name = "obj", description = "Object to load the newly created values object."),
            returnDescription = "The new values object initialized with the data from the passed object."
    )
    public Values init(Map m) {
        return new Values(m);
    }

    public Values init(Iterable i) {
        return new Values(i);
    }

    public Values init(Object o) {
        return new Values(o);
    }

    @MethodDoc(
            description = "Starts a new object of values but of type list.",
            returnDescription = "The new values object initialized as a list."
    )
    public Values list() {
        Values v = new Values();
        v.toList();
        return v;
    }

    @MethodDoc(
            description = "Starts a new object of values but of type map.",
            returnDescription = "The new values object initialized as a map."
    )
    public Values map() {
        Values v = new Values();
        v.toMap();
        return v;
    }

    @MethodDoc(
            description = "Checks whether the object is of the value type.",
            parameters = @ParameterDoc(
                    name = "obj",
                    description = "Object to be validated to check whether it is of the values type."
            ),
            returnDescription = "Result of checking whether it is of the values type or not."
    )
    public boolean is(Object o) {
        if (o == null) {
            return false;
        }
        if (o instanceof Values) {
            return true;
        }
        return false;
    }

    @MethodDoc(
            description = "Turns an object into values if possible.",
            parameters = @ParameterDoc(name = "obj", description = "Object to be converted."),
            returnDescription = "The object converted to values."
    )
    public Values cast(Object o) {
        if (o instanceof Values) {
            return (Values)o;
        }
        return null;
    }

    @MethodDoc(
            description = "Transforms an object from values to a normal list.",
            parameters = @ParameterDoc(name = "values", description = "Values object in list mode."),
            returnDescription = "A new regular list with the items from the received values object."
    )
    public List list(Values values) {
        return values.list();
    }
    public List list(Object o) {
    	if (o instanceof Values) {
    		return list((Values)o);
    	}
    	if (o instanceof List) {
    		return (List)o;
    	}
        if (o.getClass().isArray()) {
            return resource(Convert.class).arrayToList(o);
        }
    	return null;
    }

    @MethodDoc(
            description = "Transforms an object from values to a normal list.",
            parameters = @ParameterDoc(name = "values", description = "Values object in list mode."),
            returnDescription = "A new regular list with the items from the received values object."
    )
    public List toList(Values o) {
        return o.toList();
    }
    public List toList(Object o) {
    	if (o instanceof Values) {
    		return toList((Values)o);
    	}
    	if (o instanceof List) {
    		return (List)o;
    	}
        if (o.getClass().isArray()) {
            return resource(Convert.class).arrayToList(o);
        }
    	return null;
    }

    @MethodDoc(
            description = "Transforms an object from values to a normal map.",
            parameters = @ParameterDoc(name = "values", description = "Values object in map mode."),
            returnDescription = "A new regular map with the data from the received values object."
    )
    public Map map(Values o) {
        return o.map();
    }
    public Map map(Object o) {
    	if (o instanceof Values) {
    		return map((Values)o);
    	}
    	if (o instanceof Map) {
    		return (Map)o;
    	}
    	return null;
    }

    @MethodDoc(
            description = "Transforms an object from values to a normal map.",
            parameters = @ParameterDoc(name = "values", description = "Values object in map mode."),
            returnDescription = "A new regular map with the data from the received values object."
    )
    public Map toMap(Values o) {
        return o.toMap();
    }
    public Map toMap(Object o) {
    	if (o instanceof Values) {
    		return toMap((Values)o);
    	}
    	if (o instanceof Map) {
    		return (Map)o;
    	}
    	return null;
    }

    @MethodDoc(
            description = "Gets the values of a string with an array or object in JSON.",
            parameters = @ParameterDoc(name = "text", description = "JSON content."),
            returnDescription = "The values object loaded with the structure and data obtained from the JSON string."
    )
    public Values fromJSON(String content) {
        return Values.fromJSON(content);
    }

    @MethodDoc(
            description = "Convert values to JSON.",
            howToUse = @SourceCodeDoc(
                    code = "const list = _val.list()\n"
                            + "    .add(\"Item 1\")\n"
                            + "    .add(\"Item 2\")\n"
                            + "    .add(\"Item 3\")\n"
                            + "const listString = _val.toJSON(list)\n"
                            + "_out.println(`${listString}<br/>`)\n"
                            +"const map = _val.map()\n"
                            + "    .set(\"key1\", \"Value 1\")\n"
                            + "    .set(\"key2\", \"Value 2\")\n"
                            + "const mapString = _val.toJSON(map)\n"
                            + "_out.println(`${mapString}<br/>`)"
            ),
            parameters = {
                    @ParameterDoc(
                            name = "values",
                            description = "Values object to be transformed into JSON format."
                    ),
                    @ParameterDoc(
                            name = "htmlEscape",
                            description = "Turns on automatic HTML formatting of special characters that are in text values, useful for transforming accents."
                    ),
                    @ParameterDoc(
                            name = "indentFactor",
                            description = "Number of spaces that should be used in JSON indentation."
                    )
            },
            returnDescription = "JSON string with the structure and data of the values object."
    )
    public String toJSON(Values values, boolean htmlEscape, int indentFactor) {
        return values.toJSON(htmlEscape, indentFactor);
    }

    @MethodDoc(
            description = "Convert values to JSON.",
            parameters = {
                    @ParameterDoc(
                            name = "values",
                            description = "Values object to be transformed into JSON format."
                    ),
                    @ParameterDoc(
                            name = "htmlEscape",
                            description = "Turns on automatic HTML formatting of special characters that are in text values, useful for transforming accents."
                    )
            },
            returnDescription = "JSON string with the structure and data of the values object."
    )
    public String toJSON(Values values, boolean htmlEscape) {
        return values.toJSON(htmlEscape);
    }

    @MethodDoc(
            description = "Convert values to JSON.",
            parameters = {
                    @ParameterDoc(
                            name = "values",
                            description = "Values object to be transformed into JSON format."
                    ),
                    @ParameterDoc(
                            name = "indentFactor",
                            description = "Number of spaces that should be used in JSON indentation."
                    )
            },
            returnDescription = "JSON string with the structure and data of the values object."
    )
    public String toJSON(Values values, int indentFactor) {
        return values.toJSON(indentFactor);
    }

    public String toJSON(Values values) {
        return values.toJSON();
    }

    public String toJSON(List<Values> values, boolean htmlEscape, int indentFactor) {
        return Values.toJSON(values, htmlEscape, indentFactor);
    }

    public String toJSON(List<Values> values, boolean htmlEscape) {
        return Values.toJSON(values, htmlEscape);
    }

    public String toJSON(List<Values> values, int indentFactor) {
        return Values.toJSON(values, indentFactor);
    }

    public String toJSON(List<Values> values) {
        return Values.toJSON(values);
    }

    @MethodDoc(
            description = "Values type instance to store data that persists in memory, that is, the data stored here are available for all HTTP requests.",
            howToUse = @SourceCodeDoc(
                    code = "// Count kept in memory that increases with each refresh:\n"
                            + "const persistent = _val.persistent()\n"
                            + "persistent.set('counter', persistent.getInt('counter') + 1)\n"
                            + "_out.json(persistent)"
            ),
            returnDescription = "Data that is kept in memory and is available for all requests."
    )
    public Values persistent() throws ResourceException {
        try {
            String appName = resource(App.class).name();
            return org.netuno.cli.utils.PersistentMemoryData.forApp(appName);
        } catch (Exception e) {
            throw new ResourceException("val.persistent()", e);
        }
    }

    @MethodDoc(
            description = "Instance of type Values to store data that is only available during the execution of the HTTP request, it is useful to share data between scripts.",
            howToUse = @SourceCodeDoc(
                    code = "// Defines that client 10 is being processed:\n"
                            + "const global = _val.global()\n"
                            + "global.set('clienteId', 10)\n"
                            + "_out.json(global)"
            ),
            returnDescription = "Data that is shared globally between the different scripts during the execution of the HTTP call."
    )
    public Values global() throws ResourceException {
        Values config = resource(Config.class);
        Values global = config.getValues("_val:global");
        if (global == null) {
            global = new Values();
            config.set("_val:global", global);
        }
        return global;
    }
}
