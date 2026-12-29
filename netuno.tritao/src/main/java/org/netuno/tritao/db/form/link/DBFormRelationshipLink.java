package org.netuno.tritao.db.form.link;

import java.util.HashMap;
import java.util.Map;

import org.netuno.library.doc.LanguageDoc;
import org.netuno.library.doc.LibraryDoc;
import org.netuno.library.doc.LibraryTranslationDoc;
import org.netuno.library.doc.MethodDoc;
import org.netuno.library.doc.MethodTranslationDoc;
import org.netuno.library.doc.ParameterDoc;
import org.netuno.library.doc.ParameterTranslationDoc;
import org.netuno.library.doc.ReturnTranslationDoc;

/**
 * DBFormRelationshipLink - Auxiliary object to Link object
 * @author Jailton de Araujo Santos - @jailtonaraujo
 */
@LibraryDoc(
        title = "DBFormRelationshipLink",
        introduction = "Definition of the configuration of the RelationLink object to configure relationships between forms."
)
public class DBFormRelationshipLink {
    private String formLink;
    private String alias;
    private Map<String, DBFormLink> subLinks = new HashMap<>();

    public DBFormRelationshipLink(String formLink) {
        this.formLink = formLink;
    }

    public DBFormRelationshipLink(String formLink, String alias) {
        this.formLink = formLink;
        this.alias = alias;
    }

    public DBFormRelationshipLink(String formLink, DBFormLink subLink) {
        this.formLink = formLink;
        subLink.setForm(this.formLink);
        this.subLinks.put(subLink.getRelationLink().getFormLink(), subLink);
    }

    @MethodDoc(
            description = "Returns the name of the form to be related.",
            returnDescription = "The name of the form."
    )
    public String getFormLink() {
        return formLink;
    }

    @MethodDoc(
            description = "Defines the name of the form to be related.",
            parameters = @ParameterDoc(name = "form", description = "The name of the form"),
            returnDescription = "Current RelationLink object."
    )
    public DBFormRelationshipLink setFormLink(String formLink) {
        this.formLink = formLink;
        return this;
    }

    public String getAlias() {
        return alias;
    }

    public DBFormRelationshipLink setAlias(String alias) {
        this.alias = alias;
        return this;
    }

    @MethodDoc(
            description = "Returns the sub relationships",
            returnDescription = "The sub relationships."
    )
    public Map<String, DBFormLink> getSubLinks() {
        return subLinks;
    }


    @MethodDoc(
            description = "Defines the sub relationships",
            parameters = @ParameterDoc(name = "subLinks", description = "The sub relationships"),
            returnDescription = "Current RelationLink object."
    )
    public DBFormRelationshipLink setSubLinks(Map<String, DBFormLink> subLinks) {
        this.subLinks = subLinks;
        return this;
    }

    @MethodDoc(
            description = "Returns whether the current object has sub relationships.",
            returnDescription = "Whether it has sub relationships or not."
    )
    public boolean hasSubLinks() {
        return this.getSubLinks().size() > 0;
    }
}
