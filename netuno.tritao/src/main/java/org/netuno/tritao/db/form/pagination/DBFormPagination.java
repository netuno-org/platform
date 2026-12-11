package org.netuno.tritao.db.form.pagination;

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;

/**
 * Pagination - Object to config preferences of the page
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@LibraryDoc(translations = {
    @LibraryTranslationDoc(
            language = LanguageDoc.PT,
            title = "DBFormPagination",
            introduction = "Definição do objeto Pagination para configurar a paginação de resultados usando o _db.form.",
            howToUse = {}
    )
})
public class DBFormPagination {
    private int page = 1;
    private int pageSize = 10;
    private int offset = 0;
    private String distinct = null;
    private boolean useGroup = false;

    public DBFormPagination(int page, int pageSize) {
        this.page = page;
        this.pageSize = pageSize;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna o número da página atual.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the current page number.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Número da página."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The page number."
            )
        }
    )
    public int getPage() {
        return page;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna o número da página atual.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the current page number.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Número da página."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The page number."
            )
        }
    )
    public int page() {
        return page;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o número da página.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the page number.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "page", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Número da página.",
                    name = "page"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The page number."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Pagination atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Pagination object."
            )
        }
    )
    public DBFormPagination setPage(int page) {
        this.page = page;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o número da página.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the page number.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "page", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Número da página.",
                    name = "page"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The page number."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Pagination atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Pagination object."
            )
        }
    )
    public DBFormPagination page(int page) {
        this.page = page;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna a quantidade de registros por página.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the number of records per page.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Quantidade de registros por página."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The number of records per page."
            )
        }
    )
    public int getPageSize() {
        return pageSize;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna a quantidade de registros por página.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the number of records per page.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Quantidade de registros por página."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The number of records per page."
            )
        }
    )
    public int size() {
        return pageSize;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define a quantidade de registros por página.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the number of records per page.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "pageSize", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Quantidade de registros por página.",
                    name = "pageSize"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The number of records per page."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Pagination atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Pagination object."
            )
        }
    )
    public DBFormPagination setPageSize(int pageSize) {
        this.pageSize = pageSize;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define a quantidade de registros por página.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the number of records per page.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "pageSize", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Quantidade de registros por página.",
                    name = "pageSize"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The number of records per page."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Pagination atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Pagination object."
            )
        }
    )
    public DBFormPagination size(int pageSize) {
        this.pageSize = pageSize;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Calcula e retorna o deslocamento de registros a partir da página e da quantidade de registros por página.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Calculates and returns the record offset based on the page and the number of records per page.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Quantidade de registros ignorados antes do início da página."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The number of records skipped before the start of the page."
            )
        }
    )
    public int getOffset() {
        this.offset = (page - 1) * pageSize;
        return offset;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Calcula e retorna o deslocamento de registros a partir da página e da quantidade de registros por página.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Calculates and returns the record offset based on the page and the number of records per page.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Quantidade de registros ignorados antes do início da página."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The number of records skipped before the start of the page."
            )
        }
    )
    public int offset() {
        this.offset = (page - 1) * pageSize;
        return offset;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o deslocamento de registros.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the record offset.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "offset", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Quantidade de registros a serem ignorados antes do início da página.",
                    name = "offset"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The number of records to skip before the start of the page."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Pagination atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Pagination object."
            )
        }
    )
    public DBFormPagination setOffset(int offset) {
        this.offset = offset;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define o deslocamento de registros.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the record offset.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "offset", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Quantidade de registros a serem ignorados antes do início da página.",
                    name = "offset"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The number of records to skip before the start of the page."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Pagination atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Pagination object."
            )
        }
    )
    public DBFormPagination offset(int offset) {
        this.offset = offset;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna a coluna ou expressão usada na contagem distinta do total de registros.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the column or expression used in the distinct count of the total records.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Coluna ou expressão da contagem distinta, ou nulo se não definida."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The column or expression of the distinct count, or null if not defined."
            )
        }
    )
    public String getDistinct() {
        return distinct;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Retorna a coluna ou expressão usada na contagem distinta do total de registros.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Returns the column or expression used in the distinct count of the total records.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Coluna ou expressão da contagem distinta, ou nulo se não definida."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "The column or expression of the distinct count, or null if not defined."
            )
        }
    )
    public String distinct() {
        return getDistinct();
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define a coluna ou expressão usada na contagem distinta do total de registros.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the column or expression used in the distinct count of the total records.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "distinct", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Coluna ou expressão usada na contagem distinta do total de registros.",
                    name = "distinct"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The column or expression used in the distinct count of the total records."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Pagination atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Pagination object."
            )
        }
    )
    public DBFormPagination setDistinct(String distinct) {
        this.distinct = distinct;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define a coluna ou expressão usada na contagem distinta do total de registros.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines the column or expression used in the distinct count of the total records.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "distinct", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Coluna ou expressão usada na contagem distinta do total de registros.",
                    name = "distinct"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "The column or expression used in the distinct count of the total records."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Pagination atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Pagination object."
            )
        }
    )
    public DBFormPagination distinct(String distinct) {
        return setDistinct(distinct);
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Verifica se o agrupamento da consulta é aplicado na contagem do total de registros.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Checks if the query grouping is applied when counting the total records.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Verdadeiro se o agrupamento é aplicado na contagem."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "True if the grouping is applied to the count."
            )
        }
    )
    public boolean isUseGroup() {
        return useGroup;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Verifica se o agrupamento da consulta é aplicado na contagem do total de registros.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Checks if the query grouping is applied when counting the total records.",
                howToUse = {}
            )
        },
        parameters = {},
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Verdadeiro se o agrupamento é aplicado na contagem."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "True if the grouping is applied to the count."
            )
        }
    )
    public boolean useGroup() {
        return isUseGroup();
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define se o agrupamento da consulta deve ser aplicado na contagem do total de registros.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines whether the query grouping should be applied when counting the total records.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "useGroup", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Indica se o agrupamento da consulta deve ser aplicado na contagem do total de registros.",
                    name = "useGroup"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Indicates whether the query grouping should be applied when counting the total records."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Pagination atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Pagination object."
            )
        }
    )
    public DBFormPagination setUseGroup(boolean useGroup) {
        this.useGroup = useGroup;
        return this;
    }

    @MethodDoc(
        translations = {
            @MethodTranslationDoc(
                language = LanguageDoc.PT,
                description = "Define se o agrupamento da consulta deve ser aplicado na contagem do total de registros.",
                howToUse = {}
            ),
            @MethodTranslationDoc(
                language = LanguageDoc.EN,
                description = "Defines whether the query grouping should be applied when counting the total records.",
                howToUse = {}
            )
        },
        parameters = {
            @ParameterDoc(name = "useGroup", translations = {
                @ParameterTranslationDoc(
                    language = LanguageDoc.PT,
                    description = "Indica se o agrupamento da consulta deve ser aplicado na contagem do total de registros.",
                    name = "useGroup"
                ),
                @ParameterTranslationDoc(
                    language = LanguageDoc.EN,
                    description = "Indicates whether the query grouping should be applied when counting the total records."
                )
            })
        },
        returns = {
            @ReturnTranslationDoc(
                language = LanguageDoc.PT,
                description = "Objeto Pagination atual."
            ),
            @ReturnTranslationDoc(
                language = LanguageDoc.EN,
                description = "Current Pagination object."
            )
        }
    )
    public DBFormPagination useGroup(boolean useGroup) {
        return setUseGroup(useGroup);
    }
}
