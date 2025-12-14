package module.ped;
public class Agent {
    public int id, x, y;
    public Agent(int id, int x, int y) { this.id=id; this.x=x; this.y=y; }
    @Override public String toString() { return String.format("[%d,%d]", x,y); }
}
