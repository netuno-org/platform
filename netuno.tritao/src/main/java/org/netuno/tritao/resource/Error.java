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
import org.netuno.tritao.resource.util.ErrorException;

/**
 * Error - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 * @author Érica Ferreira
 */
@Resource(name = "error")
@LibraryDoc(
        title = "Error",
        introduction = "Generating general application errors and categorizing the severity of the error with the types:\n" +
                "<ul>\n" +
                "<li>trace</li>\n" +
                "<li>debug</li>\n" +
                "<li>info</li>\n" +
                "<li>warn</li>\n" +
                "<li>error</li>\n" +
                "<li>fatal</li>\n" +
                "</ul>"
)

public class Error extends ResourceBase {

    public Values data = new Values();

    public Error(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

    @MethodDoc(
            description = "Checks if an object is from type Error, Exception or Throwable.",
            parameters = @ParameterDoc(name = "object", description = "Object that will be checked."),
            returnDescription = "Returns **true** if the object is of type Error, Exception or Throwable."
    )
    public boolean is(Object o) {
        return isError(o) || isException(o) || isThrowable(o);
    }

    @MethodDoc(
            description = "Checks if an object is from type Error.",
            parameters = @ParameterDoc(name = "object", description = "Object that will be checked."),
            returnDescription = "Returns **true** if the object is of type Error."
    )
    public boolean isError(Object o) {
        if (o == null) {
            return false;
        }
        if (o instanceof java.lang.Error) {
            return true;
        }
        return false;
    }

    @MethodDoc(
            description = "Checks if an object is from type Exception.",
            parameters = @ParameterDoc(name = "object", description = "Object that will be checked."),
            returnDescription = "Returns **true** if the object is of type Exception."
    )
    public boolean isException(Object o) {
        if (o == null) {
            return false;
        }
        if (o instanceof java.lang.Exception) {
            return true;
        }
        return false;
    }

    @MethodDoc(
            description = "Checks if an object is from type Throwable.",
            parameters = @ParameterDoc(name = "object", description = "Object that will be checked."),
            returnDescription = "Returns **true** if the object is of type Throwable."
    )
    public boolean isThrowable(Object o) {
        if (o == null) {
            return false;
        }
        if (o instanceof java.lang.Throwable) {
            return true;
        }
        return false;
    }

    @MethodDoc(
            description = "Creates an error with a description message.",
            parameters = @ParameterDoc(name = "message", description = "Message that will be presented in the log.")
    )
    public ErrorException create(String message) {
        return new ErrorException(getProteu(), getHili(), message);
    }

    @MethodDoc(
            description = "Creates an error with a description message.",
            parameters = @ParameterDoc(name = "message", description = "Message that will be presented in the log.")
    )
    public java.lang.Error createError(String message) {
        return new java.lang.Error(message);
    }

    @MethodDoc(
            description = "Creates an exception with a description message.",
            parameters = @ParameterDoc(name = "message", description = "Message that will be presented in the log.")
    )
    public java.lang.Exception createException(String message) {
        return new java.lang.Exception(message);
    }

    @MethodDoc(
            description = "Creates a throwable with a description message.",
            parameters = @ParameterDoc(name = "message", description = "Message that will be presented in the log.")
    )
    public java.lang.Throwable createThrowable(String message) {
        return new java.lang.Throwable(message);
    }

    @MethodDoc(
            description = "Throws an error according to the type of object passed (Error, Exception or Throwable).",
            parameters = @ParameterDoc(name = "object", description = "Error object.")
    )
    public void raise(Object o) throws Throwable {
        if (o instanceof java.lang.Error) {
            throw (java.lang.Error) o;
        }
        if (o instanceof java.lang.Exception) {
            throw (java.lang.Exception) o;
        }
        if (o instanceof java.lang.Throwable) {
            throw (java.lang.Throwable) o;
        }
    }
    @MethodDoc(
            description = "Creates a new Values object with the values that caused the error.",
            parameters = @ParameterDoc(name = "return", description = "Values.")
    )
    public Values data() {
        return data;
    }
    @MethodDoc(
            description = "Sets the Values object with the data that originated the error.",
            parameters = @ParameterDoc(name = "retorno", description = "Values.")
    )
    public Error data(Values data) {
        this.data = data;
        return this;
    }
    @MethodDoc(
            description = "Throws an exception with a description message and a list of the methods that caused it.",
            parameters = @ParameterDoc(name = "message", description = "Message that will be presented in the log.")
    )
    public void trace(String message) {
        throw new ErrorException(getProteu(), getHili(), message).setLogTrace(true);
    }
    @MethodDoc(
            description = "Throws a throwable with a description message and a list of the methods that caused it.",
            parameters = {
                    @ParameterDoc(
                            name = "message",
                            description = "Message that will be presented in the log."
                    ),
                    @ParameterDoc(
                            name = "throwable",
                            description = "Alternative throwable to include in the log message."
                    )
            }
    )
    public void trace(String message, Throwable cause) {
        throw new ErrorException(getProteu(), getHili(), message, cause).setLogTrace(true);
    }
    @MethodDoc(
            description = "Throws an error with a description message and a list of the methods that caused it, including the given object.",
            parameters = {
                    @ParameterDoc(
                            name = "message",
                            description = "Message that will be presented in the log."
                    ),
                    @ParameterDoc(
                            name = "object",
                            description = "Alternative object to include in the error message."
                    )
            }
    )
    public void trace(String message, Object cause) {
        throw new ErrorException(getProteu(), getHili(), message, new Exception(cause.toString())).setLogTrace(true);
    }
    @MethodDoc(
            description = "Throws an exception and prints a message with the description of the exception and its object.",
            parameters = {
                    @ParameterDoc(
                            name = "message",
                            description = "Message that will be presented in the log."
                    ),
                    @ParameterDoc(
                            name = "object",
                            description = "Alternative object to include in the error message."
                    )
            }
    )
    public void debug(String message) {
        throw new ErrorException(getProteu(), getHili(), message).setLogDebug(true);
    }
    @MethodDoc(
            description = "Prints a message with the description of the debug.",
            parameters = {
                    @ParameterDoc(
                            name = "message",
                            description = "Message that will be presented in the log."
                    ),
                    @ParameterDoc(
                            name = "cause",
                            description = "Alternative throwable to include in the debug message."
                    )
            }
    )

    public void debug(String message, Throwable cause) {
        throw new ErrorException(getProteu(), getHili(), message, cause).setLogDebug(true);
    }
    @MethodDoc(
            description = "Prints a message with the description of the debug and its cause.",
            parameters = {
                    @ParameterDoc(
                            name = "message",
                            description = "Message that will be presented in the log."
                    ),
                    @ParameterDoc(
                            name = "throwable",
                            description = "Alternative throwable to include in the debug message."
                    )
            }
    )
    public void debug(String message, Object cause) {
        throw new ErrorException(getProteu(), getHili(), message, new Exception(cause.toString())).setLogDebug(true);
    }
    @MethodDoc(
            description = "Prints a message with the description of the debug and its object.",
            parameters = {
                    @ParameterDoc(
                            name = "message",
                            description = "Message that will be presented in the log."
                    ),
                    @ParameterDoc(
                            name = "object",
                            description = "Alternative object to include in the debug message."
                    )
            }
    )

    public void info(String message) {
        throw new ErrorException(getProteu(), getHili(), message).setLogInfo(true);
    }
    @MethodDoc(
            description = "Prints an informational message.",
            parameters = {
                    @ParameterDoc(
                            name = "message",
                            description = "Message that will be presented in the log."
                    ),
                    @ParameterDoc(
                            name = "cause",
                            description = "Alternative throwable to include in the info message."
                    )
            }
    )

    public void info(String message, Throwable cause) {
        throw new ErrorException(getProteu(), getHili(), message, cause).setLogInfo(true);
    }

    @MethodDoc(
            description = "Prints an informational message and a throwable.",
            parameters = {
                    @ParameterDoc(
                            name = "message",
                            description = "Message that will be presented in the log."
                    ),
                    @ParameterDoc(
                            name = "throwable",
                            description = "Alternative throwable to include in the information message."
                    )
            }
    )
    public void info(String message, Object cause) {
        throw new ErrorException(getProteu(), getHili(), message, new Exception(cause.toString())).setLogInfo(true);
    }
    @MethodDoc(
            description = "Prints a warning message.",
            parameters = @ParameterDoc(name = "message", description = "Message that will be presented in the log.")
    )
    public void warn(String message) {
        throw new ErrorException(getProteu(), getHili(), message).setLogWarn(true);
    }
    @MethodDoc(
            description = "Prints a message with the description of the warning and its throwable.",
            parameters = {
                    @ParameterDoc(
                            name = "message",
                            description = "Message that will be presented in the log."
                    ),
                    @ParameterDoc(
                            name = "throwable",
                            description = "Alternative throwable to include in the warning message."
                    )
            }
    )
    public void warn(String message, Throwable cause) {
        throw new ErrorException(getProteu(), getHili(), message, cause).setLogWarn(true);
    }
    @MethodDoc(
            description = "Prints a message with the description of the warning and its object.",
            parameters = {
                    @ParameterDoc(
                            name = "message",
                            description = "Message that will be presented in the log."
                    ),
                    @ParameterDoc(
                            name = "object",
                            description = "Alternative object to include in the warning message."
                    )
            }
    )
    public void warn(String message, Object cause) {
        throw new ErrorException(getProteu(), getHili(), message, new Exception(cause.toString())).setLogWarn(true);
    }
    @MethodDoc(
            description = "Prints an error message.",
            parameters = @ParameterDoc(name = "message", description = "Message that will be presented in the log.")
    )
    public void error(String message) {
        throw new ErrorException(getProteu(), getHili(), message).setLogError(true);
    }
    @MethodDoc(
            description = "Prints a message with the description of the error and its object.",
            parameters = {
                    @ParameterDoc(
                            name = "message",
                            description = "Message that will be presented in the log."
                    ),
                    @ParameterDoc(
                            name = "throwable",
                            description = "Alternative throwable to include in the error message."
                    )
            }
    )
    public void error(String message, Throwable cause) {
        throw new ErrorException(getProteu(), getHili(), message, cause).setLogError(true);
    }
    @MethodDoc(
            description = "Prints a message with the description of the error and its cause.",
            parameters = {
                    @ParameterDoc(
                            name = "message",
                            description = "Message that will be presented in the log."
                    ),
                    @ParameterDoc(
                            name = "throwable",
                            description = "Alternative throwable to include in the error message."
                    )
            }
    )
    public void error(String message, Object cause) {
        throw new ErrorException(getProteu(), getHili(), message, new Exception(cause.toString())).setLogError(true);
    }
    @MethodDoc(
            description = "Prints a message of type **FATAL** in the log file and in the Netuno terminal.",
            parameters = @ParameterDoc(name = "message", description = "Message that will be presented in the log.")
    )
    public void fatal(String message) {
        throw new ErrorException(getProteu(), getHili(), message).setLogFatal(true);
    }
    @MethodDoc(
            description = "Prints a message of type **FATAL** in the log file and in the Netuno terminal.",
            parameters = {
                    @ParameterDoc(
                            name = "message",
                            description = "Message that will be presented in the log."
                    ),
                    @ParameterDoc(
                            name = "throwable",
                            description = "Alternative throwable to include in the log message."
                    )
            }
    )
    public void fatal(String message, Throwable cause) {
        throw new ErrorException(getProteu(), getHili(), message, cause).setLogFatal(true);
    }
    @MethodDoc(
            description = "Prints a message of type **FATAL** in the log file and in the Netuno terminal.",
            parameters = {
                    @ParameterDoc(
                            name = "message",
                            description = "Message that will be presented in the log."
                    ),
                    @ParameterDoc(
                            name = "throwable",
                            description = "Alternative object to include in the log message."
                    )
            }
    )
    public void fatal(String message, Object cause) {
        throw new ErrorException(getProteu(), getHili(), message, new Exception(cause.toString())).setLogFatal(true);
    }


}



