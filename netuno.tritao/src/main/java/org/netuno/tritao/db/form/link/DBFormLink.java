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
@LibraryDoc(
        title = "DBFormLink",
        introduction = "Definition of the Link object configuration for relationships between forms."
)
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
            description = "Returns the name of the query's main form.",
            returnDescription = "The name of the form."
    )
    public String getForm() {
        return form;
    }

    @MethodDoc(
            description = "Defines the name of the query's main form.",
            parameters = @ParameterDoc(name = "form", description = "The name of the form"),
            returnDescription = "Current Link object."
    )
    public DBFormLink setForm(String form) {
        this.form = form;
        return this;
    }

    @MethodDoc(
            description = "Returns the alias of the Link object's main form.",
            returnDescription = "The alias of the form."
    )
    public String getAlias() {
        return alias;
    }

    @MethodDoc(
            description = "Defines the alias of the Link object's main form.",
            parameters = @ParameterDoc(name = "alias", description = "The alias of the form."),
            returnDescription = "Current Link object."
    )
    public DBFormLink setAlias(String alias) {
        this.alias = alias;
        return this;
    }

    @MethodDoc(
            description = "Returns the relationship configuration.",
            returnDescription = "Relationship configuration."
    )
    public DBFormRelationshipLink getRelationLink() {
        return relationLink;
    }

    @MethodDoc(
            description = "Defines the relationship configuration.",
            parameters = @ParameterDoc(name = "relationLink", description = "The relationship configuration."),
            returnDescription = "Current Link object."
    )
    public DBFormLink setRelationLink(DBFormRelationshipLink relationLink) {
        this.relationLink = relationLink;
        return this;
    }

    @MethodDoc(
            description = "Returns the filter configuration for the Link object's main form.",
            returnDescription = "The filters configuration."
    )
    public List<DBFormWhere> getWhere() {
        return where;
    }

    @MethodDoc(
            description = "Defines the filter configuration for the Link object's main form.",
            parameters = @ParameterDoc(name = "where", description = "The filters configuration."),
            returnDescription = "Current Link object."
    )
    public DBFormLink setWhere(List<DBFormWhere> where) {
        this.where = where;
        return this;
    }

    @MethodDoc(
            description = "Returns the join type used in the relationship.",
            returnDescription = "The join type (INNER_JOIN, LEFT_JOIN or RIGHT_JOIN)."
    )
    public JoinType getJoinType() {
        return joinType;
    }

    @MethodDoc(
            description = "Defines the join type used in the relationship.",
            parameters = @ParameterDoc(
                    name = "joinType",
                    description = "The join type (INNER_JOIN, LEFT_JOIN or RIGHT_JOIN)."
            ),
            returnDescription = "Current Link object."
    )
    public DBFormLink setJoinType(JoinType joinType) {
        this.joinType = joinType;
        return this;
    }

    @MethodDoc(
            description = "Defines a second relationship level on the current Link object.",
            parameters = @ParameterDoc(name = "formLink", description = "Name of the form to be linked."),
            returnDescription = "Current Link object."
    )
    public DBFormLink link(String formLink) {
        DBFormLink link = new DBFormLink(new DBFormRelationshipLink(formLink));
        link.setForm(this.form);
        this.relationLink.getSubLinks().put(formLink, link);
        return this;
    }

    @MethodDoc(
            description = "Defines a second relationship level on the current Link object, with an alias for the related form.",
            parameters = {
                    @ParameterDoc(name = "formLink", description = "Name of the form to be linked."),
                    @ParameterDoc(name = "alias", description = "The alias of the linked form.")
            },
            returnDescription = "Current Link object."
    )
    public DBFormLink link(String formLink, String alias) {
        DBFormLink link = new DBFormLink(new DBFormRelationshipLink(formLink, alias));
        link.setForm(this.form);
        this.relationLink.getSubLinks().put(formLink, link);
        return this;
    }

    @MethodDoc(
            description = "Adds an already configured Link object as a second relationship level on the current Link object.",
            parameters = @ParameterDoc(name = "link", description = "The Link object to be linked."),
            returnDescription = "Current Link object."
    )
    public DBFormLink link(DBFormLink link) {
        link.setForm(this.getForm());
        this.relationLink.getSubLinks().put(link.getRelationLink().getFormLink(), link);
        return this;
    }

    @MethodDoc(
            description = "Adds a filter to the linked form, if the filter is valid.",
            parameters = @ParameterDoc(name = "where", description = "The filter configuration."),
            returnDescription = "Current Link object."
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
            description = "Adds a filter to the linked form only if the condition is true.",
            parameters = {
                    @ParameterDoc(
                            name = "condition",
                            description = "The condition that determines whether the filter is added."
                    ),
                    @ParameterDoc(name = "where", description = "The filter configuration.")
            },
            returnDescription = "Current Link object."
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
            description = "Defines the relationship join type as LEFT JOIN.",
            returnDescription = "Current Link object."
    )
    public DBFormLink withLeft() {
        return this.setJoinType(JoinType.LEFT_JOIN);
    }

    @MethodDoc(
            description = "Defines the relationship join type as RIGHT JOIN.",
            returnDescription = "Current Link object."
    )
    public DBFormLink withRight() {
        return this.setJoinType(JoinType.RIGHT_JOIN);
    }

    @MethodDoc(
            description = "Defines the relationship join type as INNER JOIN.",
            returnDescription = "Current Link object."
    )
    public DBFormLink withInner() {
        return this.setJoinType(JoinType.INNER_JOIN);
    }
}
