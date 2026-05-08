package dk.itu.models.OsmModels;

import java.io.Serializable;

public class Member implements Serializable {
    private static final long serialVersionUID = 1L;

    private final OsmElement element;
    private final String role;

    public Member(OsmElement element, String role) {
        this.element = element;
        this.role = role;
    }

    public OsmElement getElement() {
        return element;
    }

    public String getRole() {
        return role;
    }
}
