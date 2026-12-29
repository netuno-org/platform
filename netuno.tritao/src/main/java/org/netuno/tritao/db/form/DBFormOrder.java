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
 * DBFormOrder - Object to config ordination preferences of the results
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@LibraryDoc(
        title = "DBFormOrder",
        introduction = "Definition of the Order object for sorting results using Query."
)
public class DBFormOrder {
    private String column;
    private String order;

    public DBFormOrder(String column, String order) {
        this.column = column;
        this.order = order;
    }

    @MethodDoc(
            description = "Returns the column that will be used in sorting.",
            returnDescription = "The name of the column."
    )
    public String getColumn() {
        return column;
    }

      @MethodDoc(
              description = "Defines the column that will be used in sorting.",
              parameters = @ParameterDoc(name = "column", description = "The name of the column."),
              returnDescription = "Current Order object."
      )
    public DBFormOrder setColumn(String column) {
        this.column = column;
        return this;
    }

    @MethodDoc(
            description = "Returns the sorting direction.",
            returnDescription = "The sorting direction."
    )
    public String getOrder() {
        return order;
    }

    @MethodDoc(
            description = "Defines the sorting direction.",
            parameters = @ParameterDoc(name = "order", description = "The sorting direction."),
            returnDescription = "Current Order object."
    )
    public DBFormOrder setOrder(String order) {
        this.order = order;
        return this;
    }
}
