package org.netuno.tritao.db.form.where;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;


import org.netuno.library.doc.*;

/**
 * Where - Object to use in db form operations
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@LibraryDoc(translations = {
    @LibraryTranslationDoc(
            language = LanguageDoc.PT,
            title = "DBFormWhere",
            introduction = "Definição da configuração do objeto Where para construção de condições nas consultas com o recurso _db.form()",
            howToUse = {}
    )
}, hasEquals = true)
public class DBFormWhere {
    private String table;
    private List<DBFormConditionalOperator> conditions = new ArrayList<DBFormConditionalOperator>();
    private boolean isValid = true;

    public DBFormWhere(String column) {
        DBFormRelationalOperator relationalOperator = new DBFormRelationalOperator(null, "");
        this.conditions.add(new DBFormConditionalOperator(column, relationalOperator));
    }

    public DBFormWhere(){}

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna o nome da tabela a qual será aplicado a condição.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the name of the table to which the condition will be applied.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Nome da tabela a qual será aplicado a condição."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The name of the table to which the condition will be applied."
            )
        }
    )
    public String getTable() {
        return table;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o nome da tabela a qual será aplicado a condição.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the name of the table to which the condition will be applied.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "tableName", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Nome da tabela a qual será aplicado a condição.",
                    name = "nomeTabela"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The name of the table to which the condition will be applied."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Where atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Where object."
            )
        }
    )
    public DBFormWhere setTable(String table) {
        this.table = table;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna as demais condições aninhadas do objeto.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the other nested conditions of the object.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Demais condições aninhadas do objeto."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The other nested conditions of the object."
            )
        }
    )
    public List<DBFormConditionalOperator> getConditions() {
        return conditions;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define as demais condições aninhadas do objeto.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the other nested conditions of the object.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "conditions", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Demais condições aninhadas do objeto.",
                    name = "conditions"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The other nested conditions of the object."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Where atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Where object."
            )
        }
    )
    public DBFormWhere setConditions(List<DBFormConditionalOperator> conditions) {
        this.conditions = conditions;
        return this;
    }

    public boolean isValid() {
        return isValid;
    }

    public DBFormWhere setValid(boolean valid) {
        isValid = valid;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define um segundo nivel condições com o operador condicional AND no objeto Where.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines a second level conditions with the conditional AND operator on the Where object.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "where", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Objeto Where do proximo nivel.",
                    name = "where"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Where object of the next level."
                )
            }),
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Where atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Where object."
            )
        }
    )
    public DBFormWhere and(DBFormWhere where) {
        conditions.add(new DBFormConditionalOperator(where, DBFormConditionalOperatorType.AND));
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define um segundo nivel condições com o operador condicional OR no objeto Where.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines a second level conditions with the conditional OR operator on the Where object.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "where", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Objeto Where do proximo nivel.",
                    name = "where"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Where object of the next level."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Where atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Where object."
            )
        }
    )
    public DBFormWhere or(DBFormWhere where) {
        conditions.add(new DBFormConditionalOperator(where, DBFormConditionalOperatorType.OR));
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define uma condição com o operador condicional AND no objeto Where.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines a condition with the conditional AND operator on the Where object.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "column", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Coluna a qual será aplicado a condição.",
                    name = "coluna"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Column to which the condition will be applied."
                )
            }),
            @ParameterDoc(name = "relationOperator", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Operador de relação da condição.",
                    name = "relationOperator"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Condition relation operator."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Where atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Where object."
            )
        }
    )
    public DBFormWhere and(String column) {
        DBFormRelationalOperator relationalOperator = new DBFormRelationalOperator(null, "");
        conditions.add(new DBFormConditionalOperator(column, DBFormConditionalOperatorType.AND, relationalOperator));
        return this;
    }


    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define uma condição com o operador condicional OR no objeto Where.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines a condition with the conditional OR operator on the Where object.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "column", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Coluna a qual será aplicado a condição.",
                    name = "coluna"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Column to which the condition will be applied."
                )
            }),
            @ParameterDoc(name = "relationOperator", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Operador de relação da condição.",
                    name = "relationOperator"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Condition relation operator."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Where atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Where object."
            )
        }
    )
    public DBFormWhere or(String column) {
        DBFormRelationalOperator relationalOperator = new DBFormRelationalOperator(null, "");
        conditions.add(new DBFormConditionalOperator(column, DBFormConditionalOperatorType.OR, relationalOperator));
        return this;
    }

    @IgnoreDoc
    private DBFormWhere addConditionalOperator(Object value, DBFormRelationalOperatorType operatorType) {
        DBFormRelationalOperator currentRelationalOperator = this.conditions.getLast().getRelationOperator();
        if (currentRelationalOperator.getOperatorType() == null) {
            this.conditions.getLast().getRelationOperator().setOperatorType(operatorType);
        }
        this.conditions.getLast().getRelationOperator().setValue(value);
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja exata ao padrão informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that is exact to the given pattern.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Volor da condição.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Conditional value."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere equal(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.Equals);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja exata ao valor informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Texto a ser comparado.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Text to be compared."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere equals(String value) {
        return this.equal(value);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja exata ao valor informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Número a ser comparado.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Number to be compared."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere equals(Number value) {
        return this.equal(value);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja exata ao valor informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Booleano a ser comparado.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Boolean to be compared."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere equals(Boolean value) {
        return this.equal(value);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja exata ao valor informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "uid", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "UUID a ser comparado.",
                    name = "uid"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "UUID to be compared."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere equals(UUID uid) {
        return this.equal(uid);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja exata ao valor informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "timestamp", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Data e hora (Timestamp) a ser comparada.",
                    name = "dataHora"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Date and time (Timestamp) to be compared."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere equals(Timestamp timestamp) {
        return this.equal(timestamp);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja exata ao valor informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "time", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Hora (Time) a ser comparada.",
                    name = "hora"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Time to be compared."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere equals(Time time) {
        return this.equal(time);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja exata ao valor informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "date", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Data (Date) a ser comparada.",
                    name = "data"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Date to be compared."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere equals(Date date) {
        return this.equal(date);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja exata ao valor informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "localDateTime", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Data e hora local (LocalDateTime) a ser comparada.",
                    name = "dataHoraLocal"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Local date and time (LocalDateTime) to be compared."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere equals(LocalDateTime localDateTime) {
        return this.equal(localDateTime);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja exata ao valor informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "localDate", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Data local (LocalDate) a ser comparada.",
                    name = "dataLocal"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Local date (LocalDate) to be compared."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere equals(LocalDate localDate) {
        return this.equal(localDate);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja exata ao valor informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that is exactly equal to the given value.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "localTime", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Hora local (LocalTime) a ser comparada.",
                    name = "horaLocal"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Local time (LocalTime) to be compared."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere equals(LocalTime localTime) {
        return this.equal(localTime);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja diferente do valor informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that is different from the given value.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Valor da condição.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Condition value."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere notEquals(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.NotEquals);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja diferente do valor informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that is different from the given value.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Valor da condição.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Condition value."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere notEqual(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.NotEquals);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que inicia com o padrão informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that starts with the given pattern.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Volor da condição.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Conditional value."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere startsWith(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.StartsWith);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que não inicia com o padrão informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that does not start with the given pattern.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Valor da condição.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Condition value."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere notStartsWith(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.NotStartsWith);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que termina com o padrão informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that ends with the given pattern.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Volor da condição.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Conditional value."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere endsWith(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.EndsWith);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que não termina com o padrão informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that does not end with the given pattern.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Valor da condição.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Condition value."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere notEndsWith(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.NotEndsWith);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que inclua o padrão informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that includes the given pattern.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Volor da condição.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Conditional value."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere contains(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.Contains);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que não contém o padrão informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that does not contain the given pattern.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Valor da condição.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Condition value."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere notContains(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.NotContains);
    }
    
    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja igual a algum dos padrões informados.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that is equal to any of the given patterns.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "values", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Volores da condição.",
                    name = "valores"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Conditional values."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere in(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.In);
    }

    public DBFormWhere in(Object ...value) {
        return this.addConditionalOperator(Arrays.stream(value).toList(), DBFormRelationalOperatorType.In);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja diferente de algum dos padrões informados.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that is different any of the given patterns.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "values", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Volores da condição.",
                    name = "valores"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Conditional values."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere notIn(Object ...value) {
        return this.addConditionalOperator(Arrays.stream(value).toList(), DBFormRelationalOperatorType.NotIn);
    }

    public DBFormWhere notIn(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.NotIn);
    }
    
    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja menor que o padrão informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters out any occurrence that is less than the given pattern.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Volor da condição.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Conditional value."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere lessThan(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.LessThan);
    }

     @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja maior que o padrão informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters out any occurrence that is greater than the given pattern.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Volor da condição.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Conditional value."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere greaterThan(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.GreaterThan);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja maior ou igual que o padrão informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters out any occurrence that is greater or equals than the given pattern.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Volor da condição.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Conditional value."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere greaterOrEqualsThan(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.GreaterOrEqualsThan);
    }
    
    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que seja menor ou igual que o padrão informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters out any occurrence that is less or equals than the given pattern.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Volor da condição.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Conditional value."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere lessOrEqualsThan(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.LessOrEqualsThan);
    }
    
    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional que filtra qualquer ocorrência que diferente do padrão informado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator that filters any occurrence that differs from the given pattern.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Volor da condição.",
                    name = "valor"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Conditional value."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Operador relacional."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relational operator."
            )
        }
    )
    public DBFormWhere different(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.Different);
    }

    public DBFormWhere inRaw(Object value) {
        return this.addConditionalOperator(value, DBFormRelationalOperatorType.InRaw);
    }

}
