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
@LibraryDoc(
        title = "DBFormPagination",
        introduction = "Definition of the Pagination object for configuring result pagination using _db.form."
)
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
            description = "Returns the current page number.",
            returnDescription = "The page number."
    )
    public int getPage() {
        return page;
    }

    @MethodDoc(
            description = "Returns the current page number.",
            returnDescription = "The page number."
    )
    public int page() {
        return page;
    }

    @MethodDoc(
            description = "Defines the page number.",
            parameters = @ParameterDoc(name = "page", description = "The page number."),
            returnDescription = "Current Pagination object."
    )
    public DBFormPagination setPage(int page) {
        this.page = page;
        return this;
    }

    @MethodDoc(
            description = "Defines the page number.",
            parameters = @ParameterDoc(name = "page", description = "The page number."),
            returnDescription = "Current Pagination object."
    )
    public DBFormPagination page(int page) {
        this.page = page;
        return this;
    }

    @MethodDoc(
            description = "Returns the number of records per page.",
            returnDescription = "The number of records per page."
    )
    public int getPageSize() {
        return pageSize;
    }

    @MethodDoc(
            description = "Returns the number of records per page.",
            returnDescription = "The number of records per page."
    )
    public int size() {
        return pageSize;
    }

    @MethodDoc(
            description = "Defines the number of records per page.",
            parameters = @ParameterDoc(name = "pageSize", description = "The number of records per page."),
            returnDescription = "Current Pagination object."
    )
    public DBFormPagination setPageSize(int pageSize) {
        this.pageSize = pageSize;
        return this;
    }

    @MethodDoc(
            description = "Defines the number of records per page.",
            parameters = @ParameterDoc(name = "pageSize", description = "The number of records per page."),
            returnDescription = "Current Pagination object."
    )
    public DBFormPagination size(int pageSize) {
        this.pageSize = pageSize;
        return this;
    }

    @MethodDoc(
            description = "Calculates and returns the record offset based on the page and the number of records per page.",
            returnDescription = "The number of records skipped before the start of the page."
    )
    public int getOffset() {
        this.offset = (page - 1) * pageSize;
        return offset;
    }

    @MethodDoc(
            description = "Calculates and returns the record offset based on the page and the number of records per page.",
            returnDescription = "The number of records skipped before the start of the page."
    )
    public int offset() {
        this.offset = (page - 1) * pageSize;
        return offset;
    }

    @MethodDoc(
            description = "Defines the record offset.",
            parameters = @ParameterDoc(
                    name = "offset",
                    description = "The number of records to skip before the start of the page."
            ),
            returnDescription = "Current Pagination object."
    )
    public DBFormPagination setOffset(int offset) {
        this.offset = offset;
        return this;
    }

    @MethodDoc(
            description = "Defines the record offset.",
            parameters = @ParameterDoc(
                    name = "offset",
                    description = "The number of records to skip before the start of the page."
            ),
            returnDescription = "Current Pagination object."
    )
    public DBFormPagination offset(int offset) {
        this.offset = offset;
        return this;
    }

    @MethodDoc(
            description = "Returns the column or expression used in the distinct count of the total records.",
            returnDescription = "The column or expression of the distinct count, or null if not defined."
    )
    public String getDistinct() {
        return distinct;
    }

    @MethodDoc(
            description = "Returns the column or expression used in the distinct count of the total records.",
            returnDescription = "The column or expression of the distinct count, or null if not defined."
    )
    public String distinct() {
        return getDistinct();
    }

    @MethodDoc(
            description = "Defines the column or expression used in the distinct count of the total records.",
            parameters = @ParameterDoc(
                    name = "distinct",
                    description = "The column or expression used in the distinct count of the total records."
            ),
            returnDescription = "Current Pagination object."
    )
    public DBFormPagination setDistinct(String distinct) {
        this.distinct = distinct;
        return this;
    }

    @MethodDoc(
            description = "Defines the column or expression used in the distinct count of the total records.",
            parameters = @ParameterDoc(
                    name = "distinct",
                    description = "The column or expression used in the distinct count of the total records."
            ),
            returnDescription = "Current Pagination object."
    )
    public DBFormPagination distinct(String distinct) {
        return setDistinct(distinct);
    }

    @MethodDoc(
            description = "Checks if the query grouping is applied when counting the total records.",
            returnDescription = "True if the grouping is applied to the count."
    )
    public boolean isUseGroup() {
        return useGroup;
    }

    @MethodDoc(
            description = "Checks if the query grouping is applied when counting the total records.",
            returnDescription = "True if the grouping is applied to the count."
    )
    public boolean useGroup() {
        return isUseGroup();
    }

    @MethodDoc(
            description = "Defines whether the query grouping should be applied when counting the total records.",
            parameters = @ParameterDoc(
                    name = "useGroup",
                    description = "Indicates whether the query grouping should be applied when counting the total records."
            ),
            returnDescription = "Current Pagination object."
    )
    public DBFormPagination setUseGroup(boolean useGroup) {
        this.useGroup = useGroup;
        return this;
    }

    @MethodDoc(
            description = "Defines whether the query grouping should be applied when counting the total records.",
            parameters = @ParameterDoc(
                    name = "useGroup",
                    description = "Indicates whether the query grouping should be applied when counting the total records."
            ),
            returnDescription = "Current Pagination object."
    )
    public DBFormPagination useGroup(boolean useGroup) {
        return setUseGroup(useGroup);
    }
}
