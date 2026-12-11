package org.netuno.tritao.db.form.link;

import org.netuno.tritao.db.form.join.JoinType;
import org.netuno.tritao.db.form.where.DBFormWhere;

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;

import java.util.ArrayList;
import java.util.List;

/**
 * DBFormLink - Main object to link different forms via form resource
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@LibraryDoc(translations = {
    @LibraryTranslationDoc(
            language = LanguageDoc.PT,
            title = "DBFormLink",
            introduction = "Definição da configuração do objeto Link para realcionamento entre formularios.",
            howToUse = {}
    )
})
public class DBFormLink {
    private String form;
    private String alias;
    private DBFormRelationshipLink relationLink;
    private JoinType joinType = JoinType.INNER_JOIN;
    private List<DBFormWhere> where = new ArrayList<>();

    public DBFormLink(String form, DBFormRelationshipLink relationLink) {
        this.form = form;
        this.relationLink = relationLink;
    }

    public DBFormLink(DBFormRelationshipLink relationLink) {
        this.relationLink = relationLink;
    }

    public DBFormLink(DBFormRelationshipLink relationLink, DBFormWhere where) {
        this.relationLink = relationLink;
        this.where.add(where);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna o nome do formulario principal da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the name of the query's main form.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Nome do formulario."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The name of the form."
            )
        }
    )
    public String getForm() {
        return form;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o nome do formulario principal da consulta.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the name of the query's main form.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "form", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Nome do formulario.",
                    name = "form"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The name of the form"
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Link atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Link object."
            )
        }
    )
    public DBFormLink setForm(String form) {
        this.form = form;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna o alias do formulário principal do objeto Link.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the alias of the Link object's main form.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Alias do formulário."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The alias of the form."
            )
        }
    )
    public String getAlias() {
        return alias;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o alias do formulário principal do objeto Link.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the alias of the Link object's main form.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "alias", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Alias do formulário.",
                    name = "alias"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The alias of the form."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Link atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Link object."
            )
        }
    )
    public DBFormLink setAlias(String alias) {
        this.alias = alias;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna a configuração do relacionamento.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the relationship configuration.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Configuração do relacionamento."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Relationship configuration."
            )
        }
    )
    public DBFormRelationshipLink getRelationLink() {
        return relationLink;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define a configuração do relacionamento.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the relationship configuration.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "relationLink", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "configuração do relacionamento.",
                    name = "relationLink"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The relationship configuration."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Link atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Link object."
            )
        }
    )
    public DBFormLink setRelationLink(DBFormRelationshipLink relationLink) {
        this.relationLink = relationLink;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna a configuração dos filtros para o formulario principal do objeto Link.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the filter configuration for the Link object's main form.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Configuração dos filtros."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The filters configuration"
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
                description = "Define a configuração dos filtros para o formulario principal do objeto Link.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the filter configuration for the Link object's main form.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "where", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "configuração dos filtros.",
                    name = "where"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The filters configuration."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Link atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Link object."
            )
        }
    )
    public DBFormLink setWhere(List<DBFormWhere> where) {
        this.where = where;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna o tipo de junção usado no relacionamento.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the join type used in the relationship.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Tipo de junção (INNER_JOIN, LEFT_JOIN ou RIGHT_JOIN)."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The join type (INNER_JOIN, LEFT_JOIN or RIGHT_JOIN)."
            )
        }
    )
    public JoinType getJoinType() {
        return joinType;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o tipo de junção usado no relacionamento.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the join type used in the relationship.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "joinType", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Tipo de junção (INNER_JOIN, LEFT_JOIN ou RIGHT_JOIN).",
                    name = "joinType"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The join type (INNER_JOIN, LEFT_JOIN or RIGHT_JOIN)."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Link atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Link object."
            )
        }
    )
    public DBFormLink setJoinType(JoinType joinType) {
        this.joinType = joinType;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define um segundo nivel de relacionamento no objeto Link atual.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines a second relationship level on the current Link object.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "formLink", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Nome do formulario a relacionar.",
                    name = "formLink"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Name of the form to be listed."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Link atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Link object."
            )
        }
    )
    public DBFormLink link(String formLink) {
        DBFormLink link = new DBFormLink(new DBFormRelationshipLink(formLink));
        link.setForm(this.form);
        this.relationLink.getSubLinks().put(formLink, link);
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define um segundo nível de relacionamento no objeto Link atual, com um alias para o formulário relacionado.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines a second relationship level on the current Link object, with an alias for the related form.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "formLink", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Nome do formulário a relacionar.",
                    name = "formLink"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Name of the form to be linked."
                )
            }),
            @ParameterDoc(name = "alias", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Alias do formulário relacionado.",
                    name = "alias"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The alias of the linked form."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Link atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Link object."
            )
        }
    )
    public DBFormLink link(String formLink, String alias) {
        DBFormLink link = new DBFormLink(new DBFormRelationshipLink(formLink, alias));
        link.setForm(this.form);
        this.relationLink.getSubLinks().put(formLink, link);
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Adiciona um objeto Link já configurado como segundo nível de relacionamento no objeto Link atual.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Adds an already configured Link object as a second relationship level on the current Link object.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "link", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Objeto Link a relacionar.",
                    name = "link"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The Link object to be linked."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Link atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Link object."
            )
        }
    )
    public DBFormLink link(DBFormLink link) {
        link.setForm(this.getForm());
        this.relationLink.getSubLinks().put(link.getRelationLink().getFormLink(), link);
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Adiciona um filtro ao formulário relacionado, caso o filtro seja válido.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Adds a filter to the linked form, if the filter is valid.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "where", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Configuração do filtro.",
                    name = "where"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The filter configuration."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Link atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Link object."
            )
        }
    )
    public DBFormLink where(DBFormWhere where) {
        if (where.isValid()) {
            where.setTable(
                this.relationLink.getAlias() != null && !this.relationLink.getAlias().isBlank() && !this.relationLink.getAlias().isEmpty()
                    ? this.relationLink.getAlias()
                    : this.relationLink.getFormLink()
            );
            this.where.add(where);
        }
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Adiciona um filtro ao formulário relacionado somente se a condição for verdadeira.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Adds a filter to the linked form only if the condition is true.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "condition", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Condição que determina se o filtro será adicionado.",
                    name = "condition"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The condition that determines whether the filter is added."
                )
            }),
            @ParameterDoc(name = "where", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Configuração do filtro.",
                    name = "where"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The filter configuration."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Link atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Link object."
            )
        }
    )
    public DBFormLink whereIf(boolean condition, DBFormWhere where) {
        if (condition) {
            where.setTable(
                    this.relationLink.getAlias() != null && !this.relationLink.getAlias().isBlank() && !this.relationLink.getAlias().isEmpty()
                            ? this.relationLink.getAlias()
                            : this.relationLink.getFormLink()
            );
            this.where.add(where);
        }
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o tipo de junção do relacionamento como LEFT JOIN.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the relationship join type as LEFT JOIN.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Link atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Link object."
            )
        }
    )
    public DBFormLink withLeft() {
        return this.setJoinType(JoinType.LEFT_JOIN);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o tipo de junção do relacionamento como RIGHT JOIN.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the relationship join type as RIGHT JOIN.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Link atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Link object."
            )
        }
    )
    public DBFormLink withRight() {
        return this.setJoinType(JoinType.RIGHT_JOIN);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o tipo de junção do relacionamento como INNER JOIN.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the relationship join type as INNER JOIN.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Link atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Link object."
            )
        }
    )
    public DBFormLink withInner() {
        return this.setJoinType(JoinType.INNER_JOIN);
    }
}
