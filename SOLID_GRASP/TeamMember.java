
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class TeamMember {
    private final UUID id;
    private final String name;
    private final String email;
    private final Set<Role> roles;

    public TeamMember(String name, String email, Set<Role> roles) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.email = email;
        this.roles = roles == null ? Collections.emptySet() : Collections.unmodifiableSet(EnumSet.copyOf(roles));
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public boolean joinProject(Project project) {
        return project.addMember(this);
    }

    public boolean leaveProject(Project project) {
        return project.removeMember(this);
    }

    public Set<Role> getRoles() {
        return roles;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof TeamMember))
            return false;
        TeamMember that = (TeamMember) o;
        return id.equals(that.id);
    }

    @Override
    public String toString() {
        return String.format("TeamMember{id=%s, name='%s', email='%s'}", id, name, email);
    }
}
