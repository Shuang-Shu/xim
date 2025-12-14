package module.ped;
import engine.chunk.AbstractChunkNode;
import module.grid.HasGrid;
public class PedChunk extends AbstractChunkNode<Agent, HasGrid> {
    public PedChunk(int id) { super(id); }
    @Override public void onTick(HasGrid ctx) {}
}
