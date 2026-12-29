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

import org.apache.logging.log4j.LogManager;
import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.tritao.Service;
import org.netuno.tritao.config.Config;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.event.ResourceEventType;
import org.netuno.tritao.resource.util.ResourceException;
import org.netuno.tritao.resource.event.ResourceEvent;

/**
 * CRON - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "cron")
@LibraryDoc(
        title = "Cron",
        introduction = "Resource for scheduling periodic executions. \n" +
                "This resource uses the <a href=\"http://www.quartz-scheduler.org/\" target=\"_blank\">Quartz Scheduler</a> library for execution scheduling." +
                "\n" +
                "When using Cron, you must configure the expression that defines when the job will be executed.\n" +
                "Below are instructions on how the configuration should be done.\n" +
                "\n" +
                "#### Supported Cron expression formats\n" +
                "\n" +
                "|FIELD NAME |\tREQUIRED |\tACCEPTED VALUES | ALLOWED SPECIAL CHARACTERS |\n" +
                "| ------- |:------:|:-----------:|--------------|\n" +
                "| Seconds |\tYES |\t0-59\t| , - * / |\n" +
                "| Minutes | YES\t| 0-59\t| , - * / |\n" +
                "| Hours\t| YES\t| 0-23\t| , - * / |\n" +
                "| Day of Month |\tYES\t| 1-31\t| , - * ? / L W |\n" +
                "| Month\t| YES\t| 1-12 or JAN-DEC\t| , - * / |\n" +
                "| Day of Week\t| YES\t| 1-7 or SUN-SAT\t| , - * ? / L # |\n" +
                "| Year\t| NO\t| empty, 1970-2099\t| , - * / |\n" +
                "\n" +
                "#### Examples of Cron expressions\n" +
                "\n" +
                "|EXPRESSION | MEANING |\n" +
                "| ------- |------|\n" +
                "| 1 * * * * ?\t| Runs at second 1 of every minute. |\n"+
                "| 0 0 12 * * ?\t| Starts at 12:00 p.m. (noon) every day |\n" +
                "| 0 15 10 ? * *\t| Starts at 10:15 a.m. every day |\n" +
                "| 0 15 10 * * ?\t| Starts at 10:15 a.m. every day |\n" +
                "| 0 15 10 * * ? *\t| Starts at 10:15 a.m. every day |\n" +
                "| 0 15 10 * * ? 2005\t| Starts at 10:15 a.m. every day during the year 2005 |\n" +
                "| 0 * 14 * * ?\t| Starts every minute starting at 2:00 p.m. and ends at 2:59 p.m., every day |\n" +
                "| 0 0/5 14 * * ?\t| Starts every 5 minutes starting at 2:00 p.m. and ends at 2:55 p.m., every day |\n" +
                "| 0 0/5 14,18 * * ?\t| Starts every 5 minutes starting at 2:00 p.m. and ends at 2:55 p.m. Then it starts every 5 minutes starting at 6:00 p.m. and ends at 6:55 p.m., every day |\n" +
                "| 0 0-5 14 * * ?\t| Starts every minute starting at 2:00 p.m. and ends at 2:05 p.m., every day |\n" +
                "| 0 10,44 14 ? 3 WED | Starts at 2:10 p.m. and at 2:44 p.m. every Wednesday in March. |\n" +
                "| 0 15 10 ? * MON-FRI\t| Starts at 10:15 a.m. every weekday (Monday to Friday) |\n" +
                "| 0 15 10 15 * ?\t| Starts at 10:15 a.m. on the 15th day of each month |\n" +
                "| 0 15 10 L * ?\t| Starts at 10:15 a.m. on the last day of each month |\n" +
                "| 0 15 10 L-2 * ?\t| Starts at 10:15 a.m. on the second-to-last day of each month |\n" +
                "| 0 15 10 ? * 6L\t| Starts at 10:15 a.m. on the last Friday of each month |\n" +
                "| 0 15 10 ? * 6L\t| Starts at 10:15 a.m. on the last Friday of each month |\n" +
                "| 0 15 10 ? * 6L 2002-2005\t| Starts at 10:15 a.m. on the last Friday of each month during the years 2002, 2003, 2004 and 2005 |\n" +
                "| 0 15 10 ? * 6#3\t| Starts at 10:15 a.m. on the third Friday of each month |\n" +
                "| 0 0 12 1/5 * ?\t| Starts at 12:00 p.m. every 5 days of each month, starting on the first day of each month. |\n" +
                "| 0 11 11 11 11 ?\t| Starts on November 11 at 11:11 a.m. |"
)
public class Cron extends ResourceBase {
    private static String GLOBAL_SECRET = null;
    
    private static org.apache.logging.log4j.Logger logger = LogManager.getLogger(Cron.class);

    public Cron(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }
    
    @ResourceEvent(type= ResourceEventType.BeforeEnvironment)
    private void beforeEnvironment() {
        Values cronConfig = getProteu().getConfig().getValues("_app:config").getValues("cron");
        if (cronConfig != null) {
            if (GLOBAL_SECRET == null) {
                GLOBAL_SECRET = resource(Random.class).initString().nextString();
            }
            getProteu().getConfig().set("_cron:enabled", cronConfig.getBoolean("enabled", true));
            getProteu().getConfig().set("_cron:jobs", cronConfig.getValues("jobs"));
            getProteu().getConfig().set("_cron:secret", cronConfig.getString("secret", GLOBAL_SECRET));
        }
    }
    
    @ResourceEvent(type= ResourceEventType.BeforeConfiguration)
    private void beforeConfiguration() {
        Values jobs = getProteu().getConfig().getValues("_cron:jobs");
        String secret = getProteu().getConfig().getString("_cron:secret");
        App app = resource(App.class);
        Values configCron = app.config.getValues("cron");
        if (configCron != null && configCron.isMap()) {
            if (jobs == null || !jobs.isList()) {
                Values configJobs = configCron.getValues("jobs");
                if (configJobs != null && configJobs.isList()) {
                    jobs = configJobs;
                    getProteu().getConfig().set("_cron:jobs", configJobs);
                }
            }
            if (!configCron.getString("secret").isEmpty()) {
                secret = configCron.getString("secret");
                getProteu().getConfig().set("_cron:secret", secret);
            }
        }
    }
    
    @ResourceEvent(type= ResourceEventType.BeforeInitialization)
    private void beforeInitialization() {
        config();
    }
    
    @ResourceEvent(type= ResourceEventType.BeforeServiceConfiguration)
    private void beforeServiceConfiguration() {
        if (!getProteu().getRequestAll().getString("job").isEmpty() && !getProteu().getRequestAll().getString("secret").isEmpty()) {
            Service service = Service.getInstance(getProteu());
            for (Values schedule : schedules().listOfValues()) {
                if (schedule.has("key", getProteu().getRequestAll().getString("job"))
                        && schedule.getString("url").endsWith(Config.getUrlServices(getProteu()) + service.path)
                        && schedule.getValues("params").has("secret", getProteu().getRequestAll().getString("secret"))) {
                    service.allow();
                }
            }
        }
    }

    @MethodDoc(
            description = "Configures periodic scheduling by importing the configuration file."
    )
    public void config() throws ResourceException {
        if (!getProteu().getConfig().getBoolean("_cron:enabled", true)) {
            return;
        }
        Values jobs = getProteu().getConfig().getValues("_cron:jobs");
        String secret = getProteu().getConfig().getString("_cron:secret");
        if (jobs != null) {
            if (jobs.size() > 0 && secret.isEmpty()) {
                logger.error("Cron jobs without the main secret.");
            }
            for (Object j : jobs) {
                if (j instanceof Values) {
                    Values job = (Values)j;
                    if (!job.getBoolean("enabled", true)) {
                        continue;
                    }
                    String url = job.getString("url");
                    Values params = job.getValues("params");
                    if (params == null) {
                        params = new Values().forceMap();
                    }
                    if (params.getString("secret").isEmpty()) {
                        params.set("secret", secret);
                    }
                    schedule(job.getString("name"), job.getString("config"), url, params);
                }
            }
        }
    }

    @MethodDoc(
            description = "Creates a service execution schedule.",
            howToUse = @SourceCodeDoc(
                    code = "_cron.schedule(\"updatePrices\", \"1 * * * * ?\", \"/services/jobs/update-prices\",\n" +
                            "    _val.map()\n" +
                            "        .set(\"categoryId\", 1)\n" +
                            "        .set(\"productId\", 1)\n" +
                            ")"
            ),
            parameters = {
                    @ParameterDoc(name = "key", description = "Job ID key name."),
                    @ParameterDoc(
                            name = "config",
                            description = "Cron scheduling time expression, see the table above."
                    ),
                    @ParameterDoc(name = "url", description = "URL to be run by the job."),
                    @ParameterDoc(
                            name = "params",
                            description = "Data to pass as a parameter to the service."
                    )
            },
            returnDescription = "The current Cron instance."
    )
    public Cron schedule(String key, String config, String url, Values params) throws ResourceException {
        try {
            if (params == null) {
                params = new Values()
                        .set("job", key)
                        .set("secret", getProteu().getConfig().getString("_cron:secret"));
            }
            if (!params.hasKey("job")) {
                params.set("job", key);
            }
            if (!params.hasKey("secret")) {
                params.set("secret", getProteu().getConfig().getString("_cron:secret"));
            }
            url = Config.getFullOrLocalURL(getProteu(), url);
            params.set("app", Config.getApp(getProteu()));
            org.netuno.cli.Cron.schedule(
                    Config.getApp(getProteu()),
                    key,
                    config,
                    url,
                    params.toJSON()
            );
        } catch (Exception e) {
            throw new ResourceException("cron.schedule("+ key +")", e);
        }
        return this;
    }

    public Cron schedule(String key, String config, String url) throws ResourceException {
        return schedule(key, config, url, null);
    }

    @MethodDoc(
            description = "List of all application service schedules.",
            returnDescription = "The list of all scheduled services of the application that are configured in Cron."
    )
    public Values schedules() throws ResourceException {
        try {
            return org.netuno.cli.Cron.schedules(Config.getApp(getProteu()));
        } catch (Exception e) {
            throw new ResourceException("cron.schedules()", e);
        }
    }

    @MethodDoc(
            description = "Changes the execution state to **pause**, in this state the associated service is not executed.",
            howToUse = @SourceCodeDoc(code = "_cron.pause(\"pricesUpdate\")\n"),
            parameters = @ParameterDoc(name = "key", description = "Job ID key name."),
            returnDescription = "Whether it was possible to pause the scheduled service."
    )
    public boolean pause(String key) throws ResourceException {
        try {
            return org.netuno.cli.Cron.pause(Config.getApp(getProteu()), key);
        } catch (Exception e) {
            throw new ResourceException("cron.pause("+ key +")", e);
        }
    }

    @MethodDoc(
            description = "Changes the execution state to **resume**, after a schedule is in the _pause_ state, it can be reactivated via _resume_.",
            howToUse = @SourceCodeDoc(code = "_cron.resume(\"pricesUpdate\")\n"),
            parameters = @ParameterDoc(name = "key", description = "Job ID key name."),
            returnDescription = "Whether it was possible to continue the scheduled service."
    )
    public boolean resume(String key) throws ResourceException {
        try {
            return org.netuno.cli.Cron.resume(Config.getApp(getProteu()), key);
        } catch (Exception e) {
            throw new ResourceException("cron.resume("+ key +")", e);
        }
    }

    @MethodDoc(
            description = "Interrupts a service execution schedule.",
            howToUse = @SourceCodeDoc(code = "_cron.interrupt(\"pricesUpdate\")\n"),
            parameters = @ParameterDoc(name = "key", description = "Job ID key name."),
            returnDescription = "Whether it was possible to interrupt the scheduled service."
    )
    public boolean interrupt(String key) throws ResourceException {
        try {
            return org.netuno.cli.Cron.interrupt(Config.getApp(getProteu()), key);
        } catch (Exception e) {
            throw new ResourceException("cron.interrupt("+ key +")", e);
        }
    }

    @MethodDoc(
            description = "Removes a service execution schedule.",
            howToUse = @SourceCodeDoc(code = "_cron.delete(\"pricesUpdate\")\n"),
            parameters = @ParameterDoc(name = "key", description = "Job ID key name."),
            returnDescription = "Whether it was possible to delete the scheduled service."
    )
    public boolean delete(String key) throws ResourceException {
        try {
            return org.netuno.cli.Cron.delete(Config.getApp(getProteu()), key);
        } catch (Exception e) {
            throw new ResourceException("cron.delete("+ key +")", e);
        }
    }

    @MethodDoc(
            description = "Removes a service execution schedule.",
            howToUse = @SourceCodeDoc(code = "_cron.remove(\"pricesUpdate\")\n"),
            parameters = @ParameterDoc(name = "key", description = "Job ID key name."),
            returnDescription = "Whether it was possible to delete the scheduled service."
    )
    public boolean remove(String key) throws ResourceException {
        try {
            return org.netuno.cli.Cron.delete(Config.getApp(getProteu()), key);
        } catch (Exception e) {
            throw new ResourceException("cron.remove("+ key +")", e);
        }
    }

    @MethodDoc(
            description = "Checks if the scheduled service key exists.",
            howToUse = @SourceCodeDoc(
                    code = "if (_cron.checkExists(\"pricesUpdate\")) {\n" +
                            "    _out.print(\"The scheduled service 'pricesUpdate' exists!\")\n" +
                            "}\n"
            ),
            parameters = @ParameterDoc(name = "key", description = "Job ID key name."),
            returnDescription = "Whether the scheduled service was found."
    )
    public boolean checkExists(String key) throws ResourceException {
        try {
            return org.netuno.cli.Cron.checkExists(Config.getApp(getProteu()), key);
        } catch (Exception e) {
            throw new ResourceException("cron.checkExists("+ key +")", e);
        }
    }
}
