package org.netuno.tritao.db.form;

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;

/**
 * DBFormField - Object to manager fields of the db operations
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@LibraryDoc(translations = {
    @LibraryTranslationDoc(
            language = LanguageDoc.PT,
            title = "DBFormField",
            introduction = "Definição do objeto Field para gerir os campos (coluna, alias e valor) usados nas operações de base de dados com o Query.",
            howToUse = {}
    )
})
public class DBFormField {
    private String column;
    private String alias;
    private Object value;

    public DBFormField(String column, String alias) {
        this.column = column;
        this.alias = alias;
    }

    public DBFormField(String column, Object value) {
        this.column = column;
        this.value = value;
    }

    public DBFormField(String column) {
        this.column = column;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna a coluna associada ao campo.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the column associated with the field.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Nome da coluna."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The name of the column."
            )
        }
    )
    public String getColumn() {
        return column;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define a coluna associada ao campo.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the column associated with the field.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "column", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Nome da coluna.",
                    name = "column"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The name of the column."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Field atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Field object."
            )
        }
    )
    public DBFormField setColumn(String column) {
        this.column = column;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna o alias (nome alternativo) do campo.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the alias (alternative name) of the field.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Alias do campo."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The alias of the field."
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
                description = "Define o alias (nome alternativo) do campo.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the alias (alternative name) of the field.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "alias", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Alias do campo.",
                    name = "alias"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The alias of the field."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Field atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Field object."
            )
        }
    )
    public DBFormField setAlias(String alias) {
        this.alias = alias;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna o valor associado ao campo.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the value associated with the field.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Valor do campo."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The value of the field."
            )
        }
    )
    public Object getValue() {
        return value;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o valor associado ao campo.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the value associated with the field.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "value", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Valor do campo.",
                    name = "value"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The value of the field."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Field atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Field object."
            )
        }
    )
    public DBFormField setValue(Object value) {
        this.value = value;
        return this;
    }
}
