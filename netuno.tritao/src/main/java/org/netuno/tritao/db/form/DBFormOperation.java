package org.netuno.tritao.db.form;

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;
import org.netuno.psamata.Values;
import org.netuno.tritao.db.form.join.DBFormJoin;
import org.netuno.tritao.db.form.join.JoinType;
import org.netuno.tritao.db.form.join.DBFormRelationship;
import org.netuno.tritao.db.form.link.DBFormLink;
import org.netuno.tritao.db.form.link.LinkEngine;
import org.netuno.tritao.db.form.link.DBFormRelationshipLink;
import org.netuno.tritao.db.form.pagination.DBFormPagination;
import org.netuno.tritao.db.form.suboperation.Suboperation;
import org.netuno.tritao.db.form.suboperation.SuboperationEngine;
import org.netuno.tritao.db.form.where.DBFormWhere;

import java.util.*;

/**
 * DBFormOperation - Object main for the all db form operations
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@LibraryDoc(translations = {
        @LibraryTranslationDoc(
                language = LanguageDoc.PT,
                title = "DBFormOperation",
                introduction = "Definição da configuração do objeto Operation para operações em base de dados.",
                howToUse = {}
        )
})
public class DBFormOperation {
    private String formName;
    private List<DBFormField> fieldsToGet = new ArrayList<>();
    private List<DBFormField> fieldsToSet = new ArrayList<>();
    private List<DBFormWhere> where = new ArrayList<>();
    private Map<String, DBFormJoin> join = new HashMap<>();
    private DBFormOrder order;
    private DBFormGroup group;
    private boolean distinct;
    private DBFormPagination pagination;
    private boolean debug = false;
    private int limit = 1000;
    private List<Suboperation> suboperations = new ArrayList<>();
    private final OperationEngine operationalEngine;
    private final LinkEngine linkEngine;
    private final SuboperationEngine suboperationEngine;

    public DBFormOperation(String formName, OperationEngine operationalEngine, LinkEngine linkEngine, SuboperationEngine suboperationEngine) {
        this.formName = formName;
        this.operationalEngine = operationalEngine;
        this.linkEngine = linkEngine;
        this.suboperationEngine = suboperationEngine;
    }

    public DBFormOperation(String formName, DBFormWhere where, OperationEngine operationalEngine, LinkEngine linkEngine, SuboperationEngine suboperationEngine) {
        this.formName = formName;
        where.setTable(formName);
        this.where.add(where);
        this.operationalEngine = operationalEngine;
        this.linkEngine = linkEngine;
        this.suboperationEngine = suboperationEngine;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna o nome da tabela principal da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the name of the query's main table.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Nome da tabela principal da consulta."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The name of the query's main table."
            )
        }
    )
    public String getFormName() {
        return formName;
    }

    public List<Suboperation> getSuboperations() {
        return suboperations;
    }

    public DBFormOperation setSuboperations(List<Suboperation> suboperations) {
        this.suboperations = suboperations;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o nome da tabela principal da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the name of the query's main table.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "tableName", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Nome da tabela principal.",
                    name = "nomeTabela"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The name of the query's main table."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation setFormName(String formName) {
        this.formName = formName;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna os campos que serão obtidos na consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the fields that will be obtained in the query",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Campos que serão obtidos na consulta."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The fields that will be obtained in the query"
            )
        }
    )
    public List<DBFormField> getFieldsToGet() {
        return fieldsToGet;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define os campos que serão obtidos na consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the fields that will be obtained in the query",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "fields", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Campos que serão obtidos na consulta.",
                    name = "campos"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The fields that will be obtained in the query."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )

    public DBFormOperation setFieldsToGet(List<DBFormField> fieldsToGet) {
        this.fieldsToGet = fieldsToGet;
        return this;
    }

    public List<DBFormField> getFieldsToSet() {
        return fieldsToSet;
    }

    public DBFormOperation setFieldsToSet(List<DBFormField> fieldsToSet) {
        this.fieldsToSet = fieldsToSet;
        return this;
    }

    public DBFormOperation set(String column, Object value) {
        this.fieldsToSet.add(new DBFormField(column, value));
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna o object Where referente a tabela principal da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the Where object referring to the main table of the query.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Where da tabela principal da consulta."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Where object of the query's main table."
            )
        }
    )
    public List<DBFormWhere> getWhere() {
        return where;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o object Where referente a tabela principal da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the Where object referring to the main table of the query.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "where", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Objeto Where da tabela principal da consulta.",
                    name = "where"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Where object of the query's main table."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation setWhere(List<DBFormWhere> where) {
        this.where = where;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna os objetos Join (tabelas relacionadas) referente a tabela principal da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the Join objects (related tables) referring to the main table of the query.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objetos Join (tabelas relacionadas) referente a tabela principal da consulta."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The Join objects (related tables) referring to the main table of the query."
            )
        }
    )
    public Map<String, DBFormJoin> getJoin() {
        return join;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define os objetos Join (tabelas relacionadas) referente a tabela principal da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the Join objects (related tables) referring to the main table of the query.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "join", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Objetos Join (tabelas relacionadas) referente a tabela principal da consulta.",
                    name = "join"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The Join objects (related tables) referring to the main table of the query."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation setJoin(Map<String, DBFormJoin> join) {
        this.join = join;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna o objeto de ordenação da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the query ordering object.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto de ordenação da consulta."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The query ordering object."
            )
        }
    )
    public DBFormOrder getOrder() {
        return order;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o objeto de ordenação da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the query ordering object.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "order", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Objeto de ordenação da consulta.",
                    name = "order"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The query ordering object."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation setOrder(DBFormOrder order) {
        this.order = order;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna o objeto de agrupamento da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the query grouping object.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto de agrupamento da consulta."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The query grouping object."
            )
        }
    )
    public DBFormGroup getGroup() {
        return group;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o objeto de agrupamento da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the query grouping object.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "order", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Objeto de ordenação da consulta.",
                    name = "order"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The query grouping object."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation setGroup(DBFormGroup group) {
        this.group = group;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna se será aplicado o comando DISTINCT á consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns whether the DISTINCT command will be applied to the query.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Se será aplicado ou não."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Whether it will be applied or not."
            )
        }
    )
    public boolean isDistinct() {
        return distinct;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define se será aplicado o comando DISTINCT á consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines whether the DISTINCT command will be applied to the query.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "enabled", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Se será aplicado ou não.",
                    name = "activo"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Whether it will be applied or not."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation setDistinct(boolean distinct) {
        this.distinct = distinct;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna o objeto de configuração da paginação (se houver) da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the pagination configuration object (if any) of the query.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto de configuração da paginação (se houver) da consulta."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The pagination configuration object (if any) of the query."
            )
        }
    )
    public DBFormPagination getPagination() {
        return pagination;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o objeto de configuração da paginação (se houver) da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the pagination configuration object (if any) of the query.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "pagination", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "objeto de configuração da paginação da consulta.",
                    name = "paginacao"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "the pagination configuration object of the query."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation setPagination(DBFormPagination pagination) {
        this.pagination = pagination;
        return this;
    }


    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna se o debug está ativo ou não na consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns whether debug is active or not in the query.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Se o debug está ativo ou não na consulta."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Whether debug is active or not in the query."
            )
        }
    )
    public boolean isDebug() {
        return debug;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define se o debug está ativo ou não na consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines whether debug is active or not in the query.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "enabled", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Se o debug está ativo ou não.",
                    name = "activo"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Whether the debug is active or not."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation setDebug(boolean debug) {
        this.debug = debug;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Ativa ou desativa o debug da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Enables or disables the debug of the query.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "enabled", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Se o debug deve estar ativo ou não.",
                    name = "ativo"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Whether the debug should be active or not."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation debug(boolean enabled) {
        this.debug = enabled;
        return this;
    }

    public int getLimit() {
        return limit;
    }

    public DBFormOperation setLimit(int limit) {
        this.limit = limit > 1000 ? 1000 : limit;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o número máximo de registros retornados pela consulta (máximo de 1000).",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the maximum number of records returned by the query (maximum of 1000).",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "limit", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Número máximo de registros a retornar, valores acima de 1000 são limitados a 1000.",
                    name = "limite"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Maximum number of records to return, values above 1000 are capped at 1000."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation limit(int limit) {
        return setLimit(limit);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define uma relacão de tipo INNER JOIN com uma tabela.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines an INNER JOIN relationship with a table.",
                howToUse = {}
            )
            },
        parameters = {
            @ParameterDoc(name = "relation", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Relação do tipo INNER JOIN.",
                    name = "relacao"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "INNER JOIN type relationship."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation join(DBFormRelationship relation) {
        DBFormJoin newJoin = new DBFormJoin();
        newJoin.setTable(this.formName);
        newJoin.setRelation(relation);
        if (relation.getWhere() != null) {
            newJoin.getWhere().add(relation.getWhere());
        }
        this.join.put(relation.getTableName(), newJoin);
        return this;
    }

     @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define uma relacão de tipo LEFT JOIN com uma tabela.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines an LEFT JOIN relationship with a table.",
                howToUse = {}
            )
            },
        parameters = {
            @ParameterDoc(name = "relation", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Relação do tipo LEFT JOIN.",
                    name = "relacao"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "LEFT JOIN type relationship."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation leftJoin(DBFormRelationship relation) {
        DBFormJoin newJoin = new DBFormJoin();
        newJoin.setJoinType(JoinType.LEFT_JOIN);
        newJoin.setTable(this.formName);
        newJoin.setRelation(relation);
        if (relation.getWhere() != null) {
            newJoin.getWhere().add(relation.getWhere());
        }
        this.join.put(relation.getTableName(), newJoin);
        return this;
    }

     @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define uma relacão de tipo RIGHT JOIN com uma tabela.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines an RIGHT JOIN relationship with a table.",
                howToUse = {}
            )
            },
        parameters = {
            @ParameterDoc(name = "relation", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Relação do tipo RIGHT JOIN.",
                    name = "relacao"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "RIGHT JOIN type relationship."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation rightJoin(DBFormRelationship relation) {
        DBFormJoin newJoin = new DBFormJoin();
        newJoin.setJoinType(JoinType.RIGHT_JOIN);
        newJoin.setTable(this.formName);
        newJoin.setRelation(relation);
        if (relation.getWhere() != null) {
            newJoin.getWhere().add(relation.getWhere());
        }
        this.join.put(relation.getTableName(), newJoin);
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define um formulario para ser relacionado com a tabela principal da consulta usando os criterios do Link.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines a form to be related to the main table of the query using the Link criteria.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "formLink", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Formulario a ser relacionada.",
                    name = "formLink"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Form to be related."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation link(String formLink) {
        DBFormLink link = new DBFormLink(this.formName, new DBFormRelationshipLink(formLink));
        this.join.put(formLink, linkEngine.buildJoin(link));
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define um formulario para ser relacionado com a tabela principal da consulta usando os criterios do Link.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines a form to be related to the main table of the query using the Link criteria.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "formLink", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Formulario a ser relacionada.",
                    name = "formLink"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Form to be related."
                )
            }),
            @ParameterDoc(name = "where", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Objeto Where com as condições referente ao formulario que deseja relacionar.",
                    name = "where"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Where object with the conditions referring to the form you want to relate."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation link(String formLink, DBFormWhere where) {
        DBFormLink link = new DBFormLink(this.formName, new DBFormRelationshipLink(formLink));
        DBFormJoin join = linkEngine.buildJoin(link);
        join.getWhere().add(where.setTable(formLink));
        this.join.put(formLink, join);
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define um formulario para ser relacionado com a tabela principal da consulta usando os critérios do Link.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines a form to be related to the main table of the query using the Link criteria.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "formLink", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Formulario a ser relacionada.",
                    name = "formLink"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Form to be related."
                )
            }),
            @ParameterDoc(name = "link", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Objeto Link com uma subrelação.",
                    name = "link"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Link object with a subrelation."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation link(String formLink, DBFormLink relationLink) {
        relationLink.setForm(formLink);
        DBFormLink link = new DBFormLink(this.formName, new DBFormRelationshipLink(formLink, relationLink));
        this.join.put(formLink, linkEngine.buildJoin(link));
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define um formulario para ser relacionado com a tabela principal da consulta usando os critérios do Link.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines a form to be related to the main table of the query using the Link criteria.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "formLink", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Formulario a ser relacionada.",
                    name = "formLink"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Form to be related."
                )
            }),
            @ParameterDoc(name = "where", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Objeto Where com as condições referente ao formulario que deseja relacionar.",
                    name = "where"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Where object with the conditions referring to the form you want to relate."
                )
            }),
            @ParameterDoc(name = "link", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Objeto Link com uma subrelação.",
                    name = "link"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Link object with a subrelation."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation link(String formLink, DBFormWhere where, DBFormLink relationLink) {
        relationLink.setForm(formLink);
        DBFormLink link = new DBFormLink(this.formName, new DBFormRelationshipLink(formLink, relationLink));
        DBFormJoin join = linkEngine.buildJoin(link);
        join.getWhere().add(where.setTable(formLink));
        this.join.put(formLink, join);
        return this;
    }

    public DBFormOperation link(DBFormLink link) {
        link.setForm(this.formName);
        this.join.put(link.getRelationLink().getFormLink(), linkEngine.buildJoin(link));
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Adiciona uma coluna a ser retornada pela consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Adds a column to be returned by the query.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "column", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Nome da coluna a ser retornada.",
                    name = "coluna"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Name of the column to be returned."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation get(String column) {
        this.fieldsToGet.add(new DBFormField(column));
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Adiciona uma coluna a ser retornada pela consulta com um apelido (alias).",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Adds a column to be returned by the query with an alias.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "column", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Nome da coluna a ser retornada.",
                    name = "coluna"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Name of the column to be returned."
                )
            }),
            @ParameterDoc(name = "alias", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Apelido da coluna no resultado da consulta.",
                    name = "apelido"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Alias of the column in the query result."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation get(String column, String alias) {
        this.fieldsToGet.add(new DBFormField(column, alias));
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define a ordenação da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the ordering of the query.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "column", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Coluna para ordenação.",
                    name = "coluna"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Column for sorting."
                )
            }),
            @ParameterDoc(name = "order", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Sentido da ordenação.",
                    name = "sentido"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Meaning of ordering."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation order(String column, String order) {
        this.order = new DBFormOrder(column, order);
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o agrupamento (GROUP BY) da consulta por uma coluna.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the grouping (GROUP BY) of the query by a column.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "column", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Coluna para agrupamento.",
                    name = "coluna"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Column for grouping."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation group(String column) {
        this.group = new DBFormGroup(List.of(column));
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o agrupamento (GROUP BY) da consulta por uma ou mais colunas.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the grouping (GROUP BY) of the query by one or more columns.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "columns", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Colunas para agrupamento.",
                    name = "colunas"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Columns for grouping."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation group(String ...columns) {
        this.group = new DBFormGroup(Arrays.stream(columns).toList());
        return this;
    }

    public DBFormOperation distinct(boolean distinct) {
        this.distinct = distinct;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna todos os registros resultantes da execução da consulta, caso nenhum, retorna uma lista vazia.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns all records resulting from query execution, if none, returns an empty list.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Lista de registros."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "List of records."
            )
        }
    )
    public List<Values> all() {
        return operationalEngine.all(this);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna o primeiro registro resultante da execução da consulta, caso nenhum, retorna null.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the first record resulting from the query execution, if none, returns null.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Primeiro registro do resultado."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "First record of the result."
            )
        }
    )
    public Values first() {
        return operationalEngine.first(this);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna Pagina com os items resultante da execução da consulta de forma paginada e demais dados da paginação.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns Page with the items resulting from executing the query in a paged form and other pagination data.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "pagination", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Objeto Pagination com as configurações da paginação.",
                    name = "paginacao"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Pagination object with pagination settings."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Pagina com os items e demais dados da paginação."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Page with items and other pagination data."
            )
        }
    )
    public Values page(DBFormPagination pagination) {
        return operationalEngine.page(this.setPagination(pagination)).toValues();
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna Pagina com os items resultante da execução da consulta de forma paginada e demais dados da paginação.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns Page with the items resulting from executing the query in a paged form and other pagination data.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "page", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Numero da página de rigistos.",
                    name = "page"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Records page number."
                )
            }),
            @ParameterDoc(name = "size", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Quantidade de registos por página.",
                    name = "size"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Number of records per page."
                )
            })    
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Pagina com os items e demais dados da paginação."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Page with items and other pagination data."
            )
        }
    )
    public Values page(int page, int pageSize) {
        return operationalEngine.page(
            this.setPagination(new DBFormPagination(page, pageSize))
        ).toValues();
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Adiciona uma condição Where à consulta, aplicada somente se o Where for válido.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Adds a Where condition to the query, applied only if the Where is valid.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "where", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Objeto Where com as condições da consulta.",
                    name = "where"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Where object with the query conditions."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation where(DBFormWhere where) {
        if (where.isValid()) {
            where.setTable(this.formName);
            this.where.add(where);
        }
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Aplica a condição Where somente se a condição informada for verdadeira, caso contrário a condição é ignorada na construção da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Applies the Where condition only if the given condition is true, otherwise the condition is ignored when building the query.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "condition", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Condição que define se o Where será aplicado.",
                    name = "condicao"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Condition that defines whether the Where will be applied."
                )
            }),
            @ParameterDoc(name = "where", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Objeto Where a ser aplicado condicionalmente.",
                    name = "where"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Where object to be conditionally applied."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Query atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Query object."
            )
        }
    )
    public DBFormOperation whereIf(boolean condition, DBFormWhere where) {
        if (condition) {
            where.setTable(this.formName);
            this.where.add(where);
        }
        return this;
    }

    public DBFormOperation form(DBFormOperation suboperation) {
        this.suboperations.add(this.suboperationEngine.buildSuboperation(this.getFormName(), suboperation));
        return this;
    }

    public DBFormOperation form(DBFormOperation formToLink, String alias) {
        this.suboperations.add(
                this.suboperationEngine.buildSuboperation(this.getFormName(), formToLink)
                        .setAlias(alias)
        );
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Insere um novo registro com os valores definidos na consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Inserts a new record with the values set in the query.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto com o ID do registro inserido."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Object with the ID of the inserted record."
            )
        }
    )
    public Values insert() {
        final var data = linkEngine.fieldToValues(this.fieldsToSet);
        if (data.values().stream().anyMatch(object -> object instanceof Values)) {
            Values insertLinks = linkEngine.buildInsertLinks(this.formName, data);
            return operationalEngine.cascadeInsert(insertLinks, data, this);
        }
        linkEngine.checkForm(this.formName);
        return operationalEngine.insert(linkEngine.fieldToValues(this.fieldsToSet), this);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Insere um novo registro com os valores definidos na consulta e retorna o registro inserido.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Inserts a new record with the values set in the query and returns the inserted record.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Registro inserido."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The inserted record."
            )
        }
    )
    public Values insertAndReturn() {
        linkEngine.checkForm(this.formName);
        return operationalEngine.insertAndReturn(linkEngine.fieldToValues(this.fieldsToSet), this);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Atualiza os registros que correspondem às condições da consulta com os valores definidos.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Updates the records matching the query conditions with the values set.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto com a quantidade de registros afetados por formulário."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Object with the number of affected records by form."
            )
        }
    )
    public Values update() {
        final var data = linkEngine.fieldToValues(this.fieldsToSet);
        if (data.values().stream().anyMatch(object -> object instanceof Values)) {
            Values updateLinks = linkEngine.buildUpdateLinks(this.formName, data);
            return operationalEngine.updateCascade(data, updateLinks, this);
        }
        linkEngine.checkForm(this.formName);
        return operationalEngine.updateAll(data, this);
    }

    public Values delete() {
        return operationalEngine.deleteAll(this);
    }

    public Values delete(String... forms) {
        Values deleteLinks = linkEngine.buildDeleteLinks(this.formName, Arrays.stream(forms).toList());
        return operationalEngine.cascadeDelete(deleteLinks, this);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna a quantidade de registros que correspondem às condições da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the number of records matching the query conditions.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Quantidade de registros."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Number of records."
            )
        }
    )
    public long count() {
        return operationalEngine.count(this);
    }
}
