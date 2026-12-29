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

package org.netuno.tritao.doc;

import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Collectors;

import org.netuno.library.doc.FieldDoc;
import org.netuno.library.doc.FieldTranslationDoc;
import org.netuno.library.doc.IgnoreDoc;
import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;
import org.netuno.library.doc.SourceCodeDoc;
import org.netuno.library.doc.SourceCodeTypeDoc;
import org.netuno.psamata.Values;
import org.netuno.psamata.io.File;
import org.netuno.psamata.io.IO;
import org.netuno.psamata.io.InputStream;
import org.netuno.psamata.io.OutputStream;
import org.netuno.tritao.resource.Resource;
import org.netuno.tritao.resource.Storage;

public class LibraryContent {
    private enum FormatType {
        Markdown,
        TypeScript;
    }
    public static class GeneratedContents {
        private Class cls;
        private boolean resource;
        private StringBuilder markdown = new StringBuilder();
        private StringBuilder typeScriptDeclarations = new StringBuilder();
        private Values typeScriptNamespaces = new Values();
        private Values typeScriptImportObjects = new Values();
        private Values typeScriptImportResources = new Values();
        private String title = "";
        private GeneratedContents(Class cls, boolean resource) {
            this.cls = cls;
            this.resource = resource;
        }

        public Class getCls() {
            return cls;
        }

        public boolean isResource() {
            return resource;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getTitle() {
            return title;
        }

        public StringBuilder getMarkdown() {
            return markdown;
        }
        public StringBuilder getTypeScriptDeclarations() {
            return typeScriptDeclarations;
        }

        public String loadTypeScriptNamespace(String type) {
            if (type.startsWith("[")) {
                type = type.substring(2);
            }
            if (type.endsWith(";")) {
                type = type.substring(0, type.length() - 1);
            }
            if (type.endsWith("[]")) {
                type = type.substring(0, type.length() - 2);
            }
            if (type.indexOf("<") < type.lastIndexOf(">")) {
                type = type.substring(0, type.indexOf("<")) + type.substring(type.lastIndexOf(">") + 1);
            }
            String[] types = type.split("\\s\\|\\s");
            for (String t : types) {
                if (!t.contains(".")) {
                    continue;
                }
                String pack = t.substring(0, t.lastIndexOf("."));
                String name = t.substring(t.lastIndexOf(".") + 1);
                if (!typeScriptNamespaces.hasKey(pack)) {
                    typeScriptNamespaces.set(pack, new Values());
                }
                Values namespaces = typeScriptNamespaces.getValues(pack);
                if (!namespaces.contains(name)) {
                    namespaces.add(name);
                }
            }
            return type;
        }

        public Values getTypeScriptNamespaces() {
            return typeScriptNamespaces;
        }

        public void addTypeScriptImportObject(String name) {
            if (typeScriptImportObjects.contains(name)) {
                return;
            }
            typeScriptImportObjects.add(name);
        }

        public Values getTypeScriptImportObjects() {
            return typeScriptImportObjects;
        }

        public void addTypeScriptImportResource(String name, String clsName) {
            String key = name +":"+ clsName;
            if (typeScriptImportResources.contains(key)) {
                return;
            }
            typeScriptImportResources.add(key);
        }

        public Values getTypeScriptImportResources() {
            return typeScriptImportResources;
        }
    }

    private String name = null;
    private Class _class = null;
    private LanguageDoc lang = null;
    private boolean isResource = false;
    private List<Class> objects = new ArrayList<>();
    private List<Class> resources = new ArrayList<>();

    public LibraryContent(LanguageDoc lang, String name, Class _class) {
        this.lang = lang;
        this.name = name;
        this._class = _class;
    }

    public LibraryContent(LanguageDoc lang, String name, Class _class, boolean isResource, List<Class> objects, List<Class> resources) {
        this.lang = lang;
        this.name = name;
        this._class = _class;
        this.isResource = isResource;
        this.objects = objects;
        this.resources = resources;
    }

    private static String span(boolean plain, String style, String content) {
        if (plain) {
            return content;
        }
        return "<span style={{" + style + "}}>" + content + "</span>";
    }

    public GeneratedContents generate(boolean plainMarkdown) throws Exception {
        LibraryDoc libraryDoc = null;
        try {
            libraryDoc = (LibraryDoc) _class.getAnnotation(LibraryDoc.class);
        } catch (Throwable e) {
            fail(name + " | Class > " + e.getMessage());
        }
        if (libraryDoc == null) {
            System.out.println("# " + name);
            return null;
        }
        System.out.println(_class.getSuperclass().toString());
        GeneratedContents contents = new GeneratedContents(_class, isResource);
        LibraryTranslationDoc translationDoc = null;
        int sameLanguageTranslationsCounter = 0;
        for (LibraryTranslationDoc _translationDoc : libraryDoc.translations()) {
            if (_translationDoc.language() != lang) {
                continue;
            }
            translationDoc = _translationDoc;
            sameLanguageTranslationsCounter++;
            if (sameLanguageTranslationsCounter > 1) {
                fail(name + " | Class > More than 1 translations to language " + lang.name());
            }
        }
        if (translationDoc == null) {
            for (LibraryTranslationDoc _translationDoc : libraryDoc.translations()) {
                if (_translationDoc.language() == LanguageDoc.EN) {
                    translationDoc = _translationDoc;
                    break;
                }
            }
        }
        if (translationDoc == null) {
            for (LibraryTranslationDoc _translationDoc : libraryDoc.translations()) {
                if (_translationDoc.language() == LanguageDoc.PT) {
                    translationDoc = _translationDoc;
                    break;
                }
            }
        }
        String title = libraryDoc.title();
        String introduction = libraryDoc.introduction();
        SourceCodeDoc[] libraryHowToUse = libraryDoc.howToUse();
        if (translationDoc != null) {
            title = translationDoc.title();
            introduction = translationDoc.introduction();
            libraryHowToUse = translationDoc.howToUse();
        }
        if (title == null || title.isEmpty()) {
            title = _class.getSimpleName();
        }
        if (introduction == null) {
            introduction = "";
        }
        contents.getTypeScriptDeclarations().append("/**\n");
        contents.setTitle(title);
        contents.getTypeScriptDeclarations().append(" * ").append(title).append("\n");
        contents.getMarkdown().append("---\n"
                + "id: " + name + "\n"
                + "title: " + title + "\n"
                + "sidebar_label: " + title + "\n"
                + "---\n");
        contents.getMarkdown().append("\n");
        contents.getMarkdown().append(introduction);
        contents.getTypeScriptDeclarations().append(" * ").append("\n");
        for (String line : introduction.split("\n")) {
            contents.getTypeScriptDeclarations().append(" * ").append(line).append("\n");
        }
        contents.getMarkdown().append("\n");
        if (libraryHowToUse.length > 0) {
            String sourceCode = sourceCodes(libraryHowToUse);
            if (!sourceCode.isBlank()) {
                contents.getMarkdown().append("\n");
                contents.getMarkdown().append(sourceCode);
                contents.getTypeScriptDeclarations().append(" * ").append("\n");
                contents.getTypeScriptDeclarations().append(" * ").append("@example").append("\n");
                for (String line : sourceCode.split("\n")) {
                    contents.getTypeScriptDeclarations().append(" * ").append(line).append("\n");
                }
            }
        }
        contents.getMarkdown().append("\n");
        contents.getTypeScriptDeclarations().append("*/\n");
        contents.getTypeScriptDeclarations().append("interface "+ _class.getSimpleName() +" {\n");
        for (Field field : _class.getFields()) {
            //System.out.println("_"+ resource.name() +"."+ field.getName());
            FieldDoc fieldDoc = null;
            try {
                fieldDoc = field.getAnnotation(FieldDoc.class);
            } catch (Throwable e) {
                fail(name + "." + field.getName() + " | Field > " + e.getMessage());
            }

            if (fieldDoc == null) {
                continue;
            }
            sameLanguageTranslationsCounter = 0;
            FieldTranslationDoc fieldTranslationDoc = null;
            for (FieldTranslationDoc _fieldTranslationDoc : fieldDoc.translations()) {
                if (_fieldTranslationDoc.language() != lang) {
                    continue;
                }
                fieldTranslationDoc = _fieldTranslationDoc;
                sameLanguageTranslationsCounter++;
                if (sameLanguageTranslationsCounter > 1) {
                    fail(name + "." + field.getName() + " | Field > More than 1 translations to language " + lang.name());
                }
            }
            if (fieldTranslationDoc == null) {
                for (FieldTranslationDoc _fieldTranslationDoc : fieldDoc.translations()) {
                    if (_fieldTranslationDoc.language() == LanguageDoc.EN) {
                        fieldTranslationDoc = _fieldTranslationDoc;
                        break;
                    }
                }
            }
            /*System.out.println();
            System.out.println(fieldTranslationDoc.description());
            System.out.println();*/
        }
        List<Method> methods = new ArrayList<>();
        List<String> methodsProcessed = new ArrayList<>();
        List<String> methodsSignatures = new ArrayList<>();
        for (Method _method : _class.getMethods()) {
            Parameter[] parameters = _method.getParameters();
            Class[] parameterClasses = new Class[parameters.length];
            for (int i = 0; i < parameters.length; i++) {
                parameterClasses[i] = parameters[i].getType();
            }
            Method method = _class.getMethod(_method.getName(), parameterClasses);
            String methodSignature = getMethodSignature(method);
            if (!methodsSignatures.contains(methodSignature)) {
                methodsSignatures.add(methodSignature);
                methods.add(method);
            }
        }
        methods.sort((o1, o2) -> getMethodSignature(o1).compareTo(getMethodSignature(o2)));
        System.out.println("# METHODS:");
        for (Method _method : methods) {
            if (!_method.getName().equals("getValues") && !_method.getName().equals("asValues")) {
                //continue;
            }
            if (_method.getName().equals("hashCode")
                    || _method.getName().equals("getClass")
                    || _method.getName().equals("notify")
                    || _method.getName().equals("notifyAll")
                    || _method.getName().equals("wait")
                    || (_method.getName().equals("equals") && !libraryDoc.hasEquals())) {
                continue;
            }
            if (_method.getAnnotation(IgnoreDoc.class) != null) {
                continue;
            }
            if (methodsProcessed.contains(_method.getName())) {
                continue;
            }
            if (!methodsSignatures.contains(getMethodSignature(_method))) {
                continue;
            }
            methodsSignatures.remove(getMethodSignature(_method));
            MethodDoc _methodDoc = null;
            try {
                _methodDoc = _method.getAnnotation(MethodDoc.class);
            } catch (Throwable e) {
                fail(name + "." + _method.getName() + " | Method > " + e.getMessage());
            }
            if (_methodDoc == null) {
                if (_method.getName().equals("toString")) {
                    continue;
                }
            }
            System.out.println("=="+ getMethodSignature(_method));
            contents.getMarkdown().append("---\n");
            contents.getMarkdown().append("\n");
            methodsProcessed.add(_method.getName());
            contents.getMarkdown().append("## " + _method.getName() + "\n");
            contents.getMarkdown().append("\n");
            contents.getTypeScriptDeclarations().append("\t").append(_method.getName()).append(": {\n");
            methods: for (Method method : methods) {
                if (!method.getName().equals(_method.getName())) {
                    continue;
                }
                MethodDoc methodDoc = null;
                try {
                    methodDoc = method.getAnnotation(MethodDoc.class);
                } catch (Throwable e) {
                    fail(name + "." + method.getName() + " | Method > " + e.getMessage());
                }
                Parameter[] methodParameters = method.getParameters();
                if (methodDoc == null) {
                    List<Method> methodsWithDoc = methods.stream().filter(
                            (m) -> (m.getName().equals(method.getName())
                                    || camelCase("is", m.getName()).equalsIgnoreCase(method.getName())
                                    || m.getName().equalsIgnoreCase(camelCase("is", method.getName()))
                                    || camelCase("get", m.getName()).equalsIgnoreCase(method.getName())
                                    || m.getName().equalsIgnoreCase(camelCase("get", method.getName()))
                                    || camelCase("set", m.getName()).equalsIgnoreCase(method.getName())
                                    || m.getName().equalsIgnoreCase(camelCase("set", method.getName())))
                            && m.getParameterCount() >= method.getParameterCount()
                            && m.getAnnotation(MethodDoc.class) != null
                            && ((m.getReturnType() == null && method.getReturnType() == null)
                                    || (m.getReturnType() != null && method.getReturnType() != null
                                            && m.getReturnType().equals(method.getReturnType())))
                    ).collect(Collectors.toList());
                    List<Method> methodsDocumentedFound = new ArrayList<>();
                    for (Method methodWithDoc : methodsWithDoc) {
                        Parameter[] methodWithDocParameters = methodWithDoc.getParameters();
                        boolean sameParameters = true;
                        for (int i = 0; i < method.getParameterCount(); i++) {
                            Parameter docParameter = methodWithDocParameters[i];
                            Parameter parameter = methodParameters[i];
                            Class classWithDocParameter = docParameter.getType();
                            Class classParameter = parameter.getType();
                            if (classWithDocParameter.equals(java.io.InputStream.class) || classParameter.equals(java.io.InputStream.class)
                                || classWithDocParameter.equals(java.io.OutputStream.class) || classParameter.equals(java.io.OutputStream.class)
                                || classParameter.equals(java.io.File.class)) {
                                /*System.out.println("Invalid Java IO parameter documented!");
                                System.out.println(getMethodSignature(method) +" X "+ getMethodSignature(methodWithDoc));
                                System.exit(0);
                                continue methods;*/
                            }
                            boolean sameParameter = false;
                            if (classWithDocParameter.equals(classParameter)) {
                                sameParameter = true;
                            } else if ((classWithDocParameter.equals(Values.class) || classWithDocParameter.equals(Map.class))
                                && (classParameter.equals(Values.class) || classParameter.equals(Map.class))) {
                                sameParameter = true;
                            } else if ((classWithDocParameter.equals(Values.class) || classWithDocParameter.equals(List.class)
                                    || classWithDocParameter.equals(byte[].class) || classWithDocParameter.equals(short[].class)
                                    || classWithDocParameter.equals(int[].class) || classWithDocParameter.equals(long[].class)
                                    || classWithDocParameter.equals(float[].class) || classWithDocParameter.equals(double[].class)
                                    || classWithDocParameter.equals(boolean[].class) || classWithDocParameter.equals(char[].class)
                                    || classWithDocParameter.equals(String[].class))
                                && (classParameter.equals(Values.class) || classParameter.equals(List.class))
                                    || classParameter.equals(byte[].class) || classParameter.equals(short[].class)
                                    || classParameter.equals(int[].class) || classParameter.equals(long[].class)
                                    || classParameter.equals(float[].class) || classParameter.equals(double[].class)
                                    || classParameter.equals(boolean[].class) || classParameter.equals(char[].class)
                                    || classParameter.equals(String[].class)) {
                                sameParameter = true;
                            } else if ((classWithDocParameter.equals(Storage.class) || classWithDocParameter.equals(File.class) || classParameter.equals(IO.class)
                                     || classWithDocParameter.equals(InputStream.class) || classWithDocParameter.equals(OutputStream.class)
                                     || classWithDocParameter.equals(java.io.InputStream.class) || classWithDocParameter.equals(java.io.OutputStream.class))
                                && (classParameter.equals(Storage.class) || classParameter.equals(File.class) || classParameter.equals(IO.class)
                                     || classParameter.equals(InputStream.class) || classParameter.equals(OutputStream.class)
                                     || classParameter.equals(java.io.InputStream.class) || classParameter.equals(java.io.OutputStream.class))
                            ) {
                                sameParameter = true;
                            } else if ((classWithDocParameter.equals(Integer.class)
                                    || classWithDocParameter.equals(Short.class)
                                    || classParameter.equals(Long.class)
                                    || classParameter.equals(Float.class)
                                    || classParameter.equals(Double.class))
                                && (classParameter.equals(Integer.class)
                                    || classParameter.equals(Short.class)
                                    || classParameter.equals(Long.class)
                                    || classParameter.equals(Float.class)
                                    || classParameter.equals(Double.class))) {
                                sameParameter = true;
                            }
                            if (sameParameters && !sameParameter) {
                                sameParameters = false;
                            }
                        }
                        if (sameParameters) {
                            methodsDocumentedFound.add(methodWithDoc);
                        }
                    }
                    if (methodsDocumentedFound.size() == 1) {
                        methodDoc = methodsDocumentedFound.get(0).getAnnotation(MethodDoc.class);
                    } else if (methodsDocumentedFound.size() > 1) {
                        for (Method methtodDocumentedFound : methodsDocumentedFound) {
                            Parameter[] methtodDocumentedFoundParameters = methtodDocumentedFound.getParameters();
                            boolean sameParameters = true;
                            for (int i = 0; i < method.getParameterCount(); i++) {
                                Parameter docParameter = methtodDocumentedFoundParameters[i];
                                Parameter parameter = methodParameters[i];
                                if (!docParameter.getType().getName().equals(parameter.getType().getName())) {
                                    sameParameters = false;
                                }
                            }
                            if (sameParameters) {
                                System.out.println("# Same Parameters: " + getMethodSignature(methtodDocumentedFound));
                                methodDoc = methtodDocumentedFound.getAnnotation(MethodDoc.class);
                                break;
                            }
                        }
                        if (methodDoc == null) {
                            methodDoc = methodsDocumentedFound.get(0).getAnnotation(MethodDoc.class);
                        }
                    }
                    if (methodDoc == null && methodsWithDoc.size() > 0) {
                        methodDoc = methodsWithDoc.get(0).getAnnotation(MethodDoc.class);
                    }
                    if (methodDoc == null) {
                        System.out.println("# " + name + "." + method.getName());
                    }
                }
                String returnDescription = null;
                if (methodDoc != null) {
                    if (methodDoc.returns().length > 0) {
                        sameLanguageTranslationsCounter = 0;
                        ReturnTranslationDoc returnTranslationDoc = null;
                        for (ReturnTranslationDoc _returnTranslationDoc : methodDoc.returns()) {
                            if (_returnTranslationDoc.language() != lang) {
                                continue;
                            }
                            returnTranslationDoc = _returnTranslationDoc;
                            sameLanguageTranslationsCounter++;
                            if (sameLanguageTranslationsCounter > 1) {
                                fail(name + "." + method.getName() + " | Return > More than 1 translations to language " + lang.name());
                            }
                        }
                        if (returnTranslationDoc == null) {
                            for (ReturnTranslationDoc _returnTranslationDoc : methodDoc.returns()) {
                                if (_returnTranslationDoc.language() == LanguageDoc.EN) {
                                    returnTranslationDoc = _returnTranslationDoc;
                                    break;
                                }
                            }
                        }
                        if (returnTranslationDoc == null) {
                            for (ReturnTranslationDoc _returnTranslationDoc : methodDoc.returns()) {
                                if (_returnTranslationDoc.language() == LanguageDoc.PT) {
                                    returnTranslationDoc = _returnTranslationDoc;
                                    break;
                                }
                            }
                        }
                        if (returnTranslationDoc != null) {
                            returnDescription = returnTranslationDoc.description();
                        }
                    }
                    if (!methodDoc.returnDescription().isEmpty()) {
                        returnDescription = methodDoc.returnDescription();
                    }
                }
                MethodTranslationDoc methodTranslationDoc = null;
                if (methodDoc != null) {
                    sameLanguageTranslationsCounter = 0;
                    for (MethodTranslationDoc _methodTranslationDoc : methodDoc.translations()) {
                        if (_methodTranslationDoc.language() != lang) {
                            continue;
                        }
                        methodTranslationDoc = _methodTranslationDoc;
                        sameLanguageTranslationsCounter++;
                        if (sameLanguageTranslationsCounter > 1) {
                            fail(name + "." + method.getName() + " | Method > More than 1 translations to language " + lang.name());
                        }
                    }
                    if (methodTranslationDoc == null) {
                        for (MethodTranslationDoc _methodTranslationDoc : methodDoc.translations()) {
                            if (_methodTranslationDoc.language() == LanguageDoc.EN) {
                                methodTranslationDoc = _methodTranslationDoc;
                                break;
                            }
                        }
                    }
                    if (methodTranslationDoc == null) {
                        for (MethodTranslationDoc _methodTranslationDoc : methodDoc.translations()) {
                            if (_methodTranslationDoc.language() == LanguageDoc.PT) {
                                methodTranslationDoc = _methodTranslationDoc;
                                break;
                            }
                        }
                    }
                }
                String methodDescription = methodTranslationDoc != null ? methodTranslationDoc.description() : null;
                SourceCodeDoc[] methodHowToUse = methodTranslationDoc != null
                        ? methodTranslationDoc.howToUse()
                        : new SourceCodeDoc[] { };
                if (methodDoc != null && (!methodDoc.description().isEmpty() || methodDoc.howToUse().length > 0)) {
                    methodDescription = methodDoc.description();
                    methodHowToUse = methodDoc.howToUse();
                }
                contents.getMarkdown().append("---\n");
                contents.getMarkdown().append("\n");
                if (methodDoc == null || methodDoc.dependency().isEmpty()) {
                    contents.getMarkdown().append("#### ");
                    if (isResource) {
                        contents.getMarkdown().append(
                                span(plainMarkdown, "fontWeight: 'normal'", "_"+ name)
                        ).append(".");
                    }
                    contents.getMarkdown().append(
                            span(plainMarkdown, "color: '#008000'", method.getName())
                    );
                } else {
                    contents.getMarkdown().append("#### ");
                    if (isResource) {
                        contents.getMarkdown().append("`_" + name + "." + methodDoc.dependency() + "()`");
                        contents.getMarkdown().append(".");
                    }
                    contents.getMarkdown().append(
                            span(plainMarkdown, "color: '#008000'", method.getName())
                    );
                }
                if (methodDoc != null) {
                    contents.getTypeScriptDeclarations().append("\t\t").append("/**\n");
                }
                if (methodDescription != null) {
                    for (String line : methodDescription.split("\n")) {
                        if (line.isBlank()) {
                            continue;
                        }
                        contents.getTypeScriptDeclarations().append("\t\t").append(" * ").append(line).append("\n");
                    }
                    contents.getTypeScriptDeclarations().append("\t\t").append(" *\n");
                    if (methodHowToUse.length > 0) {
                        String howToUse = sourceCodes(methodHowToUse);
                        if (!howToUse.isBlank()) {
                            contents.getTypeScriptDeclarations().append("\t\t").append(" * ").append("@example").append("\n");
                            for (String line : howToUse.split("\n")) {
                                contents.getTypeScriptDeclarations().append("\t\t").append(" * ").append(line).append("\n");
                            }
                            contents.getTypeScriptDeclarations().append("\t\t").append(" *\n");
                        }
                    }
                }
                Values parameters = new Values();
                String parametersWithoutDoc = "";
                java.lang.reflect.Type[] parameterTypes = method.getGenericParameterTypes();
                for (int parameterCounter = 0; parameterCounter < method.getParameterCount(); parameterCounter++) {
                    Parameter parameter = methodParameters[parameterCounter];
                    ParameterDoc parameterDoc = null;
                    if (methodDoc != null) {
                        for (int _parameterCounter = 0; _parameterCounter < methodDoc.parameters().length; _parameterCounter++) {
                            if (_parameterCounter == parameterCounter) {
                                parameterDoc = methodDoc.parameters()[_parameterCounter];
                                break;
                            }
                        }
                    }
                    String parameterName = parameter.getName();
                    ParameterTranslationDoc parameterTranslationDoc = null;
                    String parameterDescription = null;
                    if (parameterDoc != null) {
                        sameLanguageTranslationsCounter = 0;
                        for (ParameterTranslationDoc _parameterTranslationDoc : parameterDoc.translations()) {
                            if (_parameterTranslationDoc.language() != lang) {
                                continue;
                            }
                            parameterTranslationDoc = _parameterTranslationDoc;
                            sameLanguageTranslationsCounter++;
                            if (sameLanguageTranslationsCounter > 1) {
                                fail(name + "." + method.getName() + "(" + parameterDoc.name() + ") | Parameter > More than 1 translations to language " + lang.name());
                            }
                        }
                        if (parameterTranslationDoc == null) {
                            for (ParameterTranslationDoc _parameterTranslationDoc : parameterDoc.translations()) {
                                if (_parameterTranslationDoc.language() == LanguageDoc.EN) {
                                    parameterTranslationDoc = _parameterTranslationDoc;
                                    break;
                                }
                            }
                        }
                        if (parameterTranslationDoc == null) {
                            for (ParameterTranslationDoc _parameterTranslationDoc : parameterDoc.translations()) {
                                if (_parameterTranslationDoc.language() == LanguageDoc.PT) {
                                    parameterTranslationDoc = _parameterTranslationDoc;
                                    break;
                                }
                            }
                        }
                    } else {
                        if (!parametersWithoutDoc.isEmpty()) {
                            parametersWithoutDoc += ", ";
                        }
                        parametersWithoutDoc += parameter.getName() + ":" + parameter.getType().getName();
                    }
                    if (parameterTranslationDoc != null) {
                        parameterDescription = parameterTranslationDoc.description();
                        parameterName = parameterTranslationDoc.name().isEmpty() ? parameterDoc.name() : parameterTranslationDoc.name();
                    } else if (parameterDoc != null) {
                        parameterName = parameterDoc.name();
                        if (!parameterDoc.description().isEmpty()) {
                            parameterDescription = parameterDoc.description();
                        }
                    }
                    parameters.add(
                            new Values()
                                    .set("parameter", parameter)
                                    .set("parameterDescription", parameterDescription)
                                    .set("parameterName", parameterName)
                    );
                }
                for (Values _parameter : parameters.list(Values.class)) {
                    Parameter parameter = _parameter.get("parameter");
                    String parameterName = _parameter.getString("parameterName", parameter.getName());
                    String parameterDescription = _parameter.get("parameterDescription");
                    if (parameterDescription != null) {
                        String[] lines = parameterDescription.split("\n");
                        boolean firstLine = true;
                        for (String line : lines) {
                            if (line.isBlank()) {
                                continue;
                            }
                            if (firstLine) {
                                contents.getTypeScriptDeclarations().append("\t\t").append(" * @param ");
                                contents.getTypeScriptDeclarations().append(parameterName + " - " + line + "\n");
                            } else {
                                contents.getTypeScriptDeclarations().append("\t\t").append(" *   " + line + "\n");
                            }
                            firstLine = false;
                        }
                    }
                }
                if (returnDescription != null) {
                    String[] lines = returnDescription.split("\n");
                    boolean firstLine = true;
                    for (String line : lines) {
                        if (line.isBlank()) {
                            continue;
                        }
                        if (firstLine) {
                            contents.getTypeScriptDeclarations().append("\t\t").append(" * @returns ");
                            contents.getTypeScriptDeclarations().append(line + "\n");
                        } else {
                            contents.getTypeScriptDeclarations().append("\t\t").append(" *   " + line + "\n");
                        }
                        firstLine = false;
                    }
                }
                if (methodDoc != null) {
                    contents.getTypeScriptDeclarations().append("\t\t").append(" */\n");
                }
                contents.getMarkdown().append("(");
                contents.getTypeScriptDeclarations().append("\t\t").append("(");
                int parameterCounter = -1;
                for (Values _parameter : parameters.list(Values.class)) {
                    parameterCounter++;
                    if (parameterCounter > 0) {
                        contents.getMarkdown().append(", ");
                        contents.getTypeScriptDeclarations().append(", ");
                    }
                    Parameter parameter = _parameter.get("parameter");
                    String parameterName = _parameter.getString("parameterName", parameter.getName());
                    contents.getMarkdown().append(
                            span(plainMarkdown, "color: '#FF8000'", parameterName)
                    );

                    contents.getMarkdown().append(": ");

                    contents.getMarkdown().append(
                            span(plainMarkdown, "fontWeight: 'normal', fontStyle: 'italic'", type(contents, parameterTypes[parameterCounter], FormatType.Markdown, false))
                    );

                    contents.getTypeScriptDeclarations().append(
                            switch (parameterName) {
                                case "function" -> "func";
                                case "out" -> "output";
                                case "in" -> "input";
                                case "of" -> "of_";
                                default -> parameterName;
                            }
                    );
                    contents.getTypeScriptDeclarations().append(": ");
                    contents.getTypeScriptDeclarations().append(type(contents, parameterTypes[parameterCounter], FormatType.TypeScript));
                }
                if (!parametersWithoutDoc.isEmpty()) {
                    System.out.println("# " + name + "." + method.getName() + "(" + parametersWithoutDoc + ")");
                }
                contents.getMarkdown().append(")");
                contents.getMarkdown().append(" : ");

                contents.getMarkdown().append(
                        span(plainMarkdown, "fontWeight: 'normal', fontStyle: 'italic'", type(contents, method.getGenericReturnType(), FormatType.Markdown, false))
                );

                contents.getTypeScriptDeclarations().append("): ");
                contents.getTypeScriptDeclarations().append(type(contents, method.getGenericReturnType(), FormatType.TypeScript));
                contents.getTypeScriptDeclarations().append(";\n");
                if (methodDescription != null) {
                    contents.getMarkdown().append("\n");
                    if (lang == LanguageDoc.EN) {
                        contents.getMarkdown().append("##### Description\n");
                    } else {
                        contents.getMarkdown().append("##### Descrição\n");
                    }
                    contents.getMarkdown().append("\n");
                    contents.getMarkdown().append(methodDescription);
                    contents.getMarkdown().append("\n");
                    if (methodHowToUse.length > 0) {
                        contents.getMarkdown().append("\n");
                        if (lang == LanguageDoc.EN) {
                            contents.getMarkdown().append("##### How To Use\n");
                        } else {
                            contents.getMarkdown().append("##### Como Usar\n");
                        }
                        contents.getMarkdown().append("\n");
                        contents.getMarkdown().append(sourceCodes(methodHowToUse));
                    }
                }
                contents.getMarkdown().append("\n");
                if (method.getParameters().length > 0) {
                    if (lang == LanguageDoc.EN) {
                        contents.getMarkdown().append("##### Attributes\n");
                    } else {
                        contents.getMarkdown().append("##### Atributos\n");
                    }
                    contents.getMarkdown().append("\n");
                    if (lang == LanguageDoc.EN) {
                        contents.getMarkdown().append("| NAME | TYPE | DESCRIPTION |\n");
                    } else {
                        contents.getMarkdown().append("| NOME | TIPO | DESCRIÇÃO |\n");
                    }
                    contents.getMarkdown().append("|---|---|---|\n");
                    for (Values _parameter : parameters.list(Values.class)) {
                        Parameter parameter = (Parameter) _parameter.get("parameter");
                        String parameterName = _parameter.getString("parameterName", parameter.getName());
                        String parameterDescription = _parameter.get("parameterDescription");
                        if (parameterDescription == null) {
                            contents.getMarkdown().append("| **" + parameterName + "** | " + type(contents, parameter.getType(), FormatType.Markdown) + " |   |\n");
                        } else {
                            String[] lines = parameterDescription.split("\n");
                            boolean firstLine = true;
                            for (String line : lines) {
                                if (firstLine) {
                                    contents.getMarkdown().append("| **" + parameterName + "** | " + type(contents, parameter.getType(), FormatType.Markdown) + " | " + line + " |\n");
                                } else {
                                    contents.getMarkdown().append("|   |   | " + line + " |\n");
                                }
                                firstLine = false;
                            }
                        }
                    }
                    contents.getMarkdown().append("\n");
                }
                if (lang == LanguageDoc.EN) {
                    contents.getMarkdown().append("##### Return\n");
                } else {
                    contents.getMarkdown().append("##### Retorno\n");
                }
                contents.getMarkdown().append("\n");
                contents.getMarkdown().append("( " + (type(contents, method.getReturnType(), FormatType.Markdown)) + " )\n");
                if (returnDescription != null) {
                    contents.getMarkdown().append("\n");
                    contents.getMarkdown().append(returnDescription);
                }
                contents.getMarkdown().append("\n");
                contents.getMarkdown().append("\n");
            }
            contents.getTypeScriptDeclarations().append("\t}\n");
        }
        contents.getMarkdown().append("---\n");
        contents.getMarkdown().append("\n");
        contents.getTypeScriptDeclarations().append("}\n");
        if (isResource) {
            contents.getTypeScriptDeclarations().append("declare const _"+ name +": "+ _class.getSimpleName() +";\n");
            contents.getTypeScriptDeclarations().append("export default _"+ name +";");
        } else {
            contents.getTypeScriptDeclarations().append("export default "+ _class.getSimpleName() +";");
        }
        System.out.println();
        System.out.println();
        return contents;
    }

    private String type(GeneratedContents contents, Type type, FormatType formatType) {
        return type(contents, type, formatType, true);
    }

    private String type(GeneratedContents contents, Type type, FormatType formatType, boolean style) {
        String content = switch (type.getTypeName()) {
            case "void" -> "void";
            case "java.lang.String", "String" -> "string";
            case "java.lang.Character", "C", "char" -> "char";
            case "java.lang.Byte", "B", "byte" -> "byte";
            case "java.lang.Short", "S", "short" -> "short";
            case "java.lang.Integer", "I", "int" -> "int";
            case "java.lang.Long", "Long", "long" -> "long";
            case "java.lang.Float", "Float", "float" -> "float";
            case "java.lang.Double", "Double", "double" -> "double";
            case "java.lang.Boolean", "Boolean", "boolean" -> "boolean";

            case "java.lang.String[]", "String[]" -> "string[]";
            case "[C", "java.lang.Character[]", "char[]" -> "char[]";
            case "[B", "java.lang.Byte[]", "byte[]" -> "byte[]";
            case "[S", "java.lang.Short[]", "short[]" -> "short[]";
            case "[I", "java.lang.Integer[]", "int[]" -> "int[]";
            case "[J", "java.lang.Long[]", "long[]" -> "long[]";
            case "[F", "java.lang.Float[]", "float[]" -> "float[]";
            case "[D", "java.lang.Double[]", "double[]" -> "double[]";
            case "[Z", "java.lang.Boolean[]", "boolean[]" -> "boolean[]";


            case "java.util.Map" -> "java.util.Map";
            case "java.util.List" -> "java.util.List";
            case "java.util.Collection" -> "java.util.Collection";

            default -> "";
        };
        if (!content.isEmpty()) {
            content = switch (formatType) {
                case Markdown -> style ? "_" : "";
                case TypeScript -> "";
            } + content + switch (formatType) {
                case Markdown -> style ? "_" : "";
                case TypeScript -> "";
            };
            return content;
        }
        boolean objectTypeArray = false;
        String clsName = type.getTypeName();
        if (clsName.equals("?")) {
            return switch (formatType) {
                case Markdown -> "?";
                case TypeScript -> "any";
            };
        }
        if (clsName.equals("[L")) {
            clsName = clsName.substring(2, clsName.length() - 1);
            objectTypeArray = true;
        } else if (clsName.endsWith("[]")) {
            clsName = clsName.substring(0, clsName.length() - 2);
            objectTypeArray = true;
        }
        if (clsName.contains("<")) {
            clsName = clsName.substring(0, clsName.indexOf("<"));
            if (formatType == FormatType.TypeScript
                && (
                    clsName.equals(java.util.Collection.class.getName())
                    || clsName.equals(java.util.List.class.getName())
                    || clsName.equals(java.util.ArrayList.class.getName())
                    || clsName.equals(java.util.LinkedList.class.getName())
                    || clsName.equals(java.util.Vector.class.getName())
                    || clsName.equals(java.util.Stack.class.getName())
                    || clsName.equals(java.util.Set.class.getName())
                    || clsName.equals(java.util.HashSet.class.getName())
                    || clsName.equals(java.util.LinkedHashSet.class.getName())
                    || clsName.equals(java.util.SortedSet.class.getName())
                    || clsName.equals(java.util.TreeSet.class.getName()))) {
                clsName = type.getTypeName().substring(
                        type.getTypeName().indexOf("<") + 1,
                        type.getTypeName().lastIndexOf(">")
                );
                objectTypeArray = true;
            }
        }
        Class<?> cls = null;
        if (clsName.equals(java.io.InputStream.class.getName())) {
            cls = InputStream.class;
            clsName = cls.getTypeName();
        } else if (clsName.equals(java.io.OutputStream.class.getName())) {
            cls = OutputStream.class;
            clsName = cls.getName();
        }
        if (content.isEmpty()) {
            try {
                cls = Class.forName(clsName);
            } catch (java.lang.ClassNotFoundException e) {
                content = switch (formatType) {
                    case Markdown -> style ? "_" : "";
                    case TypeScript -> "";
                };
                content += switch (formatType) {
                    case Markdown -> "?";
                    case TypeScript -> "any";
                };
                if (objectTypeArray) {
                    content += "[]";
                }
                content += switch (formatType) {
                    case Markdown -> style ? "_" : "";
                    case TypeScript -> "";
                };
                return content;
            }
            List<Class> resourcesTypes = new ArrayList<>();
            List<Class> objectsTypes = new ArrayList<>();
            boolean appendBaseClass = false;
            if (cls.isInterface()) {
                if (!clsName.equals(Map.class.getName())
                        && !cls.getName().equals(Iterable.class.getName())) {
                    for (Class c : resources) {
                        if (cls.isAssignableFrom(c)) {
                            resourcesTypes.add(c);
                        }
                    }
                }
                for (Class c : objects) {
                    if (cls.isAssignableFrom(c)) {
                        objectsTypes.add(c);
                    }
                }
                appendBaseClass = true;
            } else {
                for (Class _class : resources) {
                    if (_class.getName().equals(clsName)) {
                        resourcesTypes.add(_class);
                    }
                }
                for (Class _class : objects) {
                    if (_class.getName().equals(clsName)) {
                        objectsTypes.add(_class);
                    }
                }
            }
            for (Class _class : resourcesTypes) {
                if (!content.isEmpty()) {
                    content += switch (formatType) {
                        case Markdown -> " &#124; ";
                        case TypeScript -> " | ";
                    };
                }
                content += switch (formatType) {
                    case Markdown -> style ? "_" : "";
                    case TypeScript -> "";
                };
                Resource resource = (Resource) _class.getAnnotation(Resource.class);
                if (formatType == FormatType.Markdown) {
                    content += "[" + _class.getSimpleName() + "](/docs/library/resources/" + resource.name() + ")";
                    if (objectTypeArray) {
                        content += "[]";
                    }
                } else if (formatType == FormatType.TypeScript) {
                    if (clsName.equals(contents.getCls().getName())) {
                        content += _class.getSimpleName();
                    } else {
                        contents.addTypeScriptImportResource(resource.name(), _class.getSimpleName());
                        content += "typeof _"+ resource.name();
                    }
                    if (objectTypeArray) {
                        content += "[]";
                    }
                }
                content += switch (formatType) {
                    case Markdown -> style ? "_" : "";
                    case TypeScript -> "";
                };
            }
            for (Class _class : objectsTypes) {
                if (!content.isEmpty()) {
                    content += switch (formatType) {
                        case Markdown -> " &#124; ";
                        case TypeScript -> " | ";
                    };
                }
                content += switch (formatType) {
                    case Markdown -> style ? "_" : "";
                    case TypeScript -> "";
                };
                if (formatType == FormatType.Markdown) {
                    content += "[" + _class.getSimpleName() + "](/docs/library/objects/" + _class.getSimpleName() + ")";
                    if (objectTypeArray) {
                        content += "[]";
                    }
                } else if (formatType == FormatType.TypeScript) {
                    if (!clsName.equals(contents.getCls().getName())) {
                        contents.addTypeScriptImportObject(_class.getSimpleName());
                    }
                    content += _class.getSimpleName();
                    if (objectTypeArray) {
                        content += "[]";
                    }
                }
                content += switch (formatType) {
                    case Markdown -> style ? "_" : "";
                    case TypeScript -> "";
                };
            }
            if (appendBaseClass && !content.isEmpty()) {
                content += " | " + clsName;
            }
        }
        if (content.isEmpty()) {
            content = switch (formatType) {
                case Markdown -> style ? "_" : "";
                case TypeScript -> "";
            };
            content += switch (formatType) {
                case Markdown -> clsName;
                case TypeScript -> clsName;
                //case TypeScript -> clsName.contains(".") ? "any | "+ clsName : clsName;
            };
            if (objectTypeArray) {
                content += "[]";
            }
            content += switch (formatType) {
                case Markdown -> style ? "_" : "";
                case TypeScript -> "";
            };
            if (formatType == FormatType.Markdown && type instanceof ParameterizedType pt) {
                Type[] actualTypes = pt.getActualTypeArguments();
                if (actualTypes.length > 0) {
                    content += switch (formatType) {
                        case Markdown -> "&lt;";
                        case TypeScript -> "<";
                    };
                    boolean first = true;
                    for (Type actualType : pt.getActualTypeArguments()) {
                        if (!first) {
                            content += ", ";
                        }
                        content += type(contents, actualType, formatType, style);
                        first = false;
                    }
                    content += switch (formatType) {
                        case Markdown -> "&gt;";
                        case TypeScript -> ">";
                    };
                }
            }
        }
        if (formatType == FormatType.TypeScript) {
            contents.loadTypeScriptNamespace(content);
        }
        return content;
    }

    private String sourceCodes(SourceCodeDoc[] sourceCodeDocs) {
        String content = "";
        for (SourceCodeDoc sourceCodeDoc : sourceCodeDocs) {
            if (sourceCodeDoc.type() == SourceCodeTypeDoc.JavaScript) {
                content += "```javascript\n";
                content += sourceCodeDoc.code() + "\n";
                content += "```\n";
            }
        }
        return content;
    }

    private String getMethodSignature(Method method) {
        String signature = ""; //method.getReturnType() != null ? method.getReturnType().getName() : "";
        //signature += "@";
        signature += method.getName();
        String parameters = "";
        for (Parameter parameter : method.getParameters()) {
            if (!parameters.isEmpty()) {
                parameters += ",";
            }
            parameters += parameter.getType().getName();
        }
        signature += "("+ parameters +")";
        return signature;
    }

    private String camelCase(String first, String second) {
        return first.toLowerCase()
                + second.substring(0, 1).toUpperCase()
                + second.substring(1);
    }
}
