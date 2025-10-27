import java.util.Set;

public interface TeamManageable {
    boolean addMember(TeamMember member);
    boolean removeMember(TeamMember member);
    Set<TeamMember> getMembers();
}