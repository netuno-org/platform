package org.netuno.tritao.db.form;

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;

import java.util.List;

/**
 * DBFormGroup - Object to config group preferences of the results
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@LibraryDoc(
        title = "DBFormGroup",
        introduction = "Definition of the Group object for grouping results with Query."
)
public class DBFormGroup {
    private List<String> columns;

    public DBFormGroup(List<String> columns) {
        this.columns = columns;
    }

    @MethodDoc(
            description = "Returns the columns that will be used to perform the grouping.",
            returnDescription = "Columns."
    )
    public List<String> getColumns() {
        return columns;
    }

    @MethodDoc(
            description = "Defines the columns that will be used to perform the grouping.",
            parameters = @ParameterDoc(name = "column", description = "Columns."),
            returnDescription = "Current Group object."
    )
    public DBFormGroup setColumns(List<String> columns) {
        this.columns = columns;
        return this;
    }
}
