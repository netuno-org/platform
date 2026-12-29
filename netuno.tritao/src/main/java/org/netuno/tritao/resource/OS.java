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

import org.apache.commons.lang3.SystemUtils;
import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.psamata.io.OutputStream;
import org.netuno.psamata.io.SafePath;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.hili.Hili;

import java.io.IOException;
import java.util.List;

import org.netuno.psamata.io.File;
import org.netuno.tritao.resource.util.ResourceException;

/**
 * Operating System - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "os")
@LibraryDoc(
        title = "OS",
        introduction = "Performs the execution of commands in the operating system, manipulation of files and folders."
)
public class OS extends ResourceBase {

    public OS(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

    @MethodDoc(
            description = "Starts a new instance of the OS.",
            returnDescription = "The new instance of the OS resource."
    )
    public OS init() {
        return new OS(getProteu(), getHili());
    }

    @MethodDoc(
            description = "Gets the name of the operating system.",
            returnDescription = "The name of the operating system."
    )
    public String name() {
        return System.getProperty("os.name");
    }
    
    public String getName() {
        return name();
    }

    @MethodDoc(
            description = "Checks whether the operating system is Linux.",
            returnDescription = "Whether or not the operating system is Linux."
    )
    public boolean isLinux() {
        return SystemUtils.IS_OS_LINUX;
    }

    @MethodDoc(
            description = "Checks whether the operating system is Mac OS X.",
            returnDescription = "Whether or not the operating system is Mac OS X."
    )
    public boolean isMac() {
        return SystemUtils.IS_OS_MAC;
    }

    @MethodDoc(
            description = "Checks whether the operating system is Windows.",
            returnDescription = "Whether or not the operating system is Windows."
    )
    public boolean isWindows() {
        return SystemUtils.IS_OS_WINDOWS;
    }

    @MethodDoc(
            description = "Checks the operating system based on the passed name, which can be Linux, Mac, or Windows.",
            parameters = @ParameterDoc(
                    name = "osType",
                    description = "The type of operating system that can be Linux, Mac, or Windows."
            ),
            returnDescription = "Whether or not it is the indicated operating system."
    )
    public boolean isOS(String type) {
        type = "IS_OS_"+ type.toLowerCase().replace('-', '_');
        try {
            return ((Boolean)SystemUtils.class.getDeclaredField(type.toUpperCase()).get(SystemUtils.class)).booleanValue();
        } catch (NoSuchFieldException | SecurityException | IllegalAccessException e) {
            return false;
        }
    }

    @MethodDoc(
            description = "Provides the file manipulation object for the path in the system.",
            howToUse = @SourceCodeDoc(
                    code = "// Creates the folder structure in the system root.\n"+
                            "_os.path(\"/tmp/netuno\").mkdirs()"
            ),
            parameters = @ParameterDoc(
                    name = "path",
                    description = "Relative path of the file or folder within the application."
            ),
            returnDescription = "Returns the manipulation object for the path."
    )
    public File getPath(String path) {
        return path(path);
    }

    public File path(String path) {
        return new File(path);
    }
    
    @MethodDoc(
            description = "Gets the object of manipulation of files and folders relative to the passed path, in this case the path must be a **file**.",
            parameters = @ParameterDoc(
                    name = "path",
                    description = "The path of the **folder** for which the manipulation object should be obtained."
            ),
            returnDescription = "Instance of the file and folder manipulation object relative to the passed path, in this case a **file**."
    )
    public File file(String path) throws ResourceException {
        File file = new File(path);
        if (file.exists()) {
            if (file.isFile()) {
                return file;
            }
            throw new ResourceException("os.file("+ file.fullPath() +"):\nThe path is not a file.");
        }
        return file;
    }
    
    public File getFile(String path) throws ResourceException {
        return file(path);
    }
    
    @MethodDoc(
            description = "Checks whether the path is a **file**.",
            returnDescription = "Whether or not it is a **file**."
    )
    public boolean isFile(String path) {
        File file = new File(path);
        return file.exists() && file.isFile();
    }
    
    @MethodDoc(
            description = "Gets the object of manipulation of folders and files relative to the passed path, in this case the path must be a **folder**.",
            parameters = @ParameterDoc(
                    name = "path",
                    description = "The path of the **folder** for which the manipulation object should be obtained."
            ),
            returnDescription = "Instance of the file and folder manipulation object relative to the passed path, in this case a **folder**."
    )
    public File folder(String path) throws ResourceException {
        File file = new File(path);
        if (file.exists()) {
            if (file.isDirectory()) {
                return file;
            }
            throw new ResourceException("os.folder("+ file.fullPath() +"):\nThe path is not a folder.");
        }
        return file;
    }
    
    public File getFolder(String path) throws ResourceException {
        return folder(path);
    }
    
    @MethodDoc(
            description = "Checks whether the path is a **folder**.",
            returnDescription = "Whether or not it is a **folder**."
    )
    public boolean isFolder(String path) {
        File file = new File(path);
        return file.exists() && file.isDirectory();
    }

    public ProcessLauncher initProcess() {
        return new ProcessLauncher();
    }

    @LibraryDoc(
            title = "ProcessLauncher",
            introduction = "Managing process execution allows you to run external programs and terminal commands."
    )
    public static class ProcessLauncher extends org.netuno.psamata.os.ProcessLauncher {

        private ProcessLauncher() {
            super();
        }

        public boolean readOutput() {
            return super.readOutput();
        }

        public boolean isReadOutput() {
            return super.isReadOutput();
        }

        public ProcessLauncher readOutput(boolean readOutput) {
            super.readOutput(readOutput);
            return this;
        }

        public ProcessLauncher setReadOutput(boolean readOutput) {
            super.setReadOutput(readOutput);
            return this;
        }

        public boolean readErrorOutput() {
            return super.readErrorOutput();
        }

        public boolean isReadErrorOutput() {
            return super.isReadErrorOutput();
        }

        public ProcessLauncher readErrorOutput(boolean readErrorOutput) {
            super.readErrorOutput(readErrorOutput);
            return this;
        }

        public ProcessLauncher setReadErrorOutput(boolean readErrorOutput) {
            super.setReadErrorOutput(readErrorOutput);
            return this;
        }

        public boolean inheritOutput() {
            return super.inheritOutput();
        }

        public boolean isInheritOutput() {
            return super.isInheritOutput();
        }

        public ProcessLauncher inheritOutput(boolean inheritOutput) {
            super.inheritOutput(inheritOutput);
            return this;
        }

        public ProcessLauncher setInheritOutput(boolean inheritOutput) {
            super.setInheritOutput(inheritOutput);
            return this;
        }

        public boolean inheritErrorOutput() {
            return super.inheritErrorOutput();
        }

        public boolean isInheritErrorOutput() {
            return super.isInheritErrorOutput();
        }

        public ProcessLauncher inheritErrorOutput(boolean inheritErrorOutput) {
            super.inheritErrorOutput(inheritErrorOutput);
            return this;
        }

        public ProcessLauncher setInheritErrorOutput(boolean inheritErrorOutput) {
            super.setInheritErrorOutput(inheritErrorOutput);
            return this;
        }

        public boolean redirectErrorStream() {
            return super.redirectErrorStream();
        }

        public boolean isRedirectErrorStream() {
            return super.isRedirectErrorStream();
        }

        public ProcessLauncher redirectErrorStream(boolean redirectErrorStream) {
            super.redirectErrorStream(redirectErrorStream);
            return this;
        }

        public ProcessLauncher setRedirectErrorStream(boolean redirectErrorStream) {
            super.setRedirectErrorStream(redirectErrorStream);
            return this;
        }

        public long waitFor() {
            return super.waitFor();
        }

        public long getWaitFor() {
            return super.getWaitFor();
        }

        public ProcessLauncher waitFor(long waitFor) {
            super.waitFor(waitFor);
            return this;
        }

        public ProcessLauncher setWaitFor(long waitFor) {
            super.setWaitFor(waitFor);
            return this;
        }

        @MethodDoc(
                description = "Gets the path where the commands will be executed.",
                returnDescription = "The location where the command will be executed."
        )
        public String directory() {
            return super.directory();
        }
        public String getDirectory() {
            return super.getDirectory();
        }

        @MethodDoc(
                description = "Defines the path where the commands will be executed.",
                parameters = @ParameterDoc(
                        name = "directory",
                        description = "The location where the command will be executed."
                ),
                returnDescription = "Instance of the operating system resource."
        )
        public ProcessLauncher directory(String directory) {
            super.directory(directory);
            return this;
        }
        public ProcessLauncher setDirectory(String directory) {
            super.setDirectory(directory);
            return this;
        }

        public ProcessLauncher directory(File file) {
            super.directory(file.fullPath());
            return this;
        }
        public ProcessLauncher setDirectory(File file) {
            super.setDirectory(file);
            return this;
        }

        public ProcessLauncher directory(Storage storage) {
            return directory(storage.absolutePath());
        }
        public ProcessLauncher setDirectory(Storage storage) {
            return directory(storage);
        }

        public boolean shell() {
            return super.shell();
        }
        public boolean getShell() {
            return super.getShell();
        }

        public ProcessLauncher shell(boolean shell) {
            super.shell(shell);
            return this;
        }
        public ProcessLauncher setShell(boolean shell) {
            super.setShell(shell);
            return this;
        }

        public String shellCommand() {
            return super.shellCommand();
        }
        public String getShellCommand() {
            return super.getShellCommand();
        }

        public ProcessLauncher shellCommand(String shellCommand) {
            super.shellCommand(shellCommand);
            return this;
        }
        public ProcessLauncher setShellCommand(String shellCommand) {
            super.setShellCommand(shellCommand);
            return this;
        }

        public String shellParameter() {
            return super.shellParameter();
        }
        public String getShellParameter() {
            return super.getShellParameter();
        }

        public ProcessLauncher shellParameter(String shellParameter) {
            super.shellParameter(shellParameter);
            return this;
        }

        public ProcessLauncher setShellParameter(String shellParameter) {
            super.setShellParameter(shellParameter);
            return this;
        }

        public Values env() {
            return super.env();
        }
        public Values getEnv() {
            return super.getEnv();
        }

        public ProcessLauncher env(Values env) {
            super.env(env);
            return this;
        }

        public ProcessLauncher setEnv(Values env) {
            super.setEnv(env);
            return this;
        }

        public java.io.OutputStream outputStream() {
            return super.outputStream();
        }

        public java.io.OutputStream getOutputStream() {
            return super.outputStream();
        }

        public ProcessLauncher outputStream(java.io.OutputStream out) {
            super.outputStream(out);
            return this;
        }

        public ProcessLauncher setOutputStream(java.io.OutputStream out) {
            super.setOutputStream(out);
            return this;
        }

        public ProcessLauncher output(OutputStream out) {
            super.output(out);
            return this;
        }

        public ProcessLauncher setOutput(OutputStream out) {
            super.setOutput(out);
            return this;
        }

        public java.io.OutputStream errorOutputStream() {
            return super.errorOutputStream();
        }

        public java.io.OutputStream getErrorOutputStream() {
            return super.getErrorOutputStream();
        }

        public ProcessLauncher errorOutputStream(java.io.OutputStream err) {
            super.errorOutputStream(err);
            return this;
        }

        public ProcessLauncher setErrorStream(java.io.OutputStream err) {
            super.setErrorOutputStream(err);
            return this;
        }

        public ProcessLauncher errorOutputStream(OutputStream err) {
            super.errorOutputStream(err);
            return this;
        }

        public ProcessLauncher setErrorOutputStream(OutputStream err) {
            super.setErrorOutputStream(err);
            return this;
        }

        public boolean autoCloseOutputStreams() {
            return super.autoCloseOutputStreams();
        }

        public boolean isAutoCloseOutputStreams() {
            return super.autoCloseOutputStreams();
        }

        public ProcessLauncher autoCloseOutputStreams(boolean autoCloseOutputStreams) {
            super.autoCloseOutputStreams(autoCloseOutputStreams);
            return this;
        }

        public ProcessLauncher setAutoCloseOutputStreams(boolean autoCloseOutputStreams) {
            super.setAutoCloseOutputStreams(autoCloseOutputStreams);
            return this;
        }

        public long timeLimit() {
            return super.timeLimit();
        }

        public long getTimeLimit() {
            return super.getTimeLimit();
        }

        public ProcessLauncher timeLimit(long timeLimit) {
            super.timeLimit(timeLimit);
            return this;
        }

        public ProcessLauncher setExitDelay(long timeLimit) {
            super.setTimeLimit(timeLimit);
            return this;
        }

        @MethodDoc(
                description = "Executes a command in the operating system and obtains the result of the execution, the first item is the command and the following are parameters.",
                parameters = @ParameterDoc(
                        name = "command",
                        description = "The command and optional parameters that will be executed."
                ),
                returnDescription = "Result of executing the command in the operating system, including the output."
        )
        public ProcessResult execute(List<String> command) throws IOException, InterruptedException {
            Result result = super.execute(command);
            return result == null ? null : new ProcessResult(result);
        }

        public ProcessResult execute(Values command) throws IOException, InterruptedException {
            Result result = super.execute(command);
            return result == null ? null : new ProcessResult(result);
        }

        public ProcessResult execute(String... command) throws IOException, InterruptedException {
            Result result = super.execute(command);
            return result == null ? null : new ProcessResult(result);
        }

        public boolean await() {
            return super.await();
        }

        public boolean getAwait() {
            return super.getAwait();
        }

        public ProcessLauncher await(boolean wait) {
            super.await(wait);
            return this;
        }

        public ProcessLauncher setAwait(boolean wait) {
            super.setAwait(wait);
            return this;
        }

        public ProcessResult executeAsync(List<String> command) throws IOException {
            Result result = super.executeAsync(command);
            return result == null ? null : new ProcessResult(result);
        }

        public ProcessResult executeAsync(Values command) throws IOException {
            Result result = super.executeAsync(command);
            return result == null ? null : new ProcessResult(result);
        }

        public ProcessResult executeAsync(String... command) throws IOException {
            Result result = super.executeAsync(command);
            return result == null ? null : new ProcessResult(result);
        }

        @LibraryDoc(
                title = "ProcessResult",
                introduction = "Contains the details of the executed process or command."
        )
        public class ProcessResult extends org.netuno.psamata.os.ProcessLauncher.Result {

            private ProcessResult(Result result) {
                super(result.output(), result.outputError(), result.exitCode());
            }

            @MethodDoc(
                    description = "Gets the content resulting from the execution of the command.",
                    returnDescription = "The data obtained as a result of executing the command."
            )
            public String output() {
                return super.output();
            }

            public String getOutput() {
                return super.getOutput();
            }

            @MethodDoc(
                    description = "Gets the content of errors generated by executing the command.",
                    returnDescription = "The data obtained as a result of errors in the execution of the command."
            )
            public String outputError() {
                return super.outputError();
            }

            public String getOutputError() {
                return super.getOutputError();
            }

            @MethodDoc(
                    description = "Gets the command completion code.",
                    returnDescription = "The command completion code number."
            )
            public int exitCode() {
                return super.exitCode();
            }

            public int getExitCode() {
                return super.getExitCode();
            }

            @MethodDoc(
                    description = "Gets the content resulting from the execution of the command.",
                    returnDescription = "The data obtained as a result of executing the command."
            )
            @Override
            public String toString() {
                return super.output();
            }
        }
    }

}
