package engine.graph;

import engine.SimNode;

import java.util.HashSet;
import java.util.Set;

public class GraphNode<T> {

    public final SimNode<T> node;

    public final Set<GraphNode<?>> dependencies = new HashSet<>();

    public GraphNode(SimNode<T> node) {
        this.node = node;
    }

    public void dependsOn(GraphNode<?> parent) {
        dependencies.add(parent);
    }
}
