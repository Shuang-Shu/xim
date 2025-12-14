package engine;

import engine.graph.GraphNode;
import engine.state.Committable;
import engine.state.Transient; // Added
import java.util.*;
import java.util.stream.Stream;

public class SimEngine<T extends BaseContext> {
    private final T context;
    private final Map<SimNode<? super T>, GraphNode<? super T>> graph = new HashMap<>();
    private final List<List<SimNode<? super T>>> executionLayers = new ArrayList<>();

    private CommitPolicy commitPolicy = CommitPolicy.SERIAL;

    public SimEngine(T ctx) {
        this.context = ctx;
    }

    public void setCommitPolicy(CommitPolicy policy) {
        if (policy != null)
            this.commitPolicy = policy;
    }

    // --- DSL Handle ---
    public class TaskHandle {
        private final List<SimNode<? super T>> nodes;

        private TaskHandle(Collection<? extends SimNode<? super T>> nodes) {
            this.nodes = new ArrayList<>(nodes);
        }

        public TaskHandle after(TaskHandle... dependencies) {
            for (SimNode<? super T> myNode : this.nodes) {
                GraphNode<? super T> myGraphNode = graph.get(myNode);
                for (TaskHandle depHandle : dependencies) {
                    for (SimNode<? super T> depNode : depHandle.nodes) {
                        GraphNode<? super T> parentGraphNode = graph.get(depNode);
                        myGraphNode.dependsOn(parentGraphNode);
                    }
                }
            }
            return this;
        }
    }

    public TaskHandle plan(SimNode<? super T> node) {
        internalRegister(node);
        return new TaskHandle(Collections.singletonList(node));
    }

    public final TaskHandle planGroup(Collection<? extends SimNode<? super T>> nodes) {
        nodes.forEach(this::internalRegister);
        return new TaskHandle(nodes);
    }

    private void internalRegister(SimNode<? super T> node) {
        graph.computeIfAbsent(node, GraphNode::new);
    }

    public void start(int ticks) {
        compileDAG();
        System.out.println(">>> Engine Started.");
        System.out.println("    Layers: " + executionLayers.size());
        System.out.println("    Policy: " + commitPolicy);

        graph.keySet().forEach(n -> n.onStart(context));

        for (int i = 0; i < ticks; i++) {
            context.setTick(i);

            // === System Phase: Reset Transients ===
            // 在 Logic 开始前，自动调度所有瞬态组件的 reset
            // 这会向 CommandQueue 压入 "Clear" 指令
            for (Transient t : context.getAllTransients()) {
                t.reset();
            }

            // === Phase 1: Logic (Read/Compute/Schedule) ===
            // 用户逻辑产生 "Add" 指令，压入 CommandQueue (位于 Clear 之后)
            for (List<SimNode<? super T>> layer : executionLayers) {
                layer.parallelStream().forEach(n -> n.onTick(context));
            }

            // === Phase 2: Commit (Write) ===
            // 按顺序执行: Clear -> Add A -> Add B
            Stream<Committable> stream = context.getAllStates().stream();
            if (commitPolicy == CommitPolicy.PARALLEL) {
                stream = stream.parallel();
            }
            stream.forEach(Committable::commit);

            System.out.println("Tick " + i + " done.");
        }
    }

    private void compileDAG() {
        executionLayers.clear();
        Map<SimNode<? super T>, Integer> nodeLevels = new HashMap<>();
        for (SimNode<? super T> node : graph.keySet())
            calcLevel(node, nodeLevels, new ArrayList<>());
        int maxLevel = nodeLevels.values().stream().mapToInt(i -> i).max().orElse(-1);
        for (int i = 0; i <= maxLevel; i++)
            executionLayers.add(new ArrayList<>());
        nodeLevels.forEach((node, level) -> executionLayers.get(level).add(node));
    }

    private int calcLevel(SimNode<? super T> node, Map<SimNode<? super T>, Integer> memo,
            List<SimNode<? super T>> path) {
        if (memo.containsKey(node))
            return memo.get(node);
        if (path.contains(node))
            throw new IllegalStateException("Cycle detected!");
        path.add(node);
        int maxParentLevel = -1;
        GraphNode<? super T> gNode = graph.get(node);
        for (GraphNode<?> parentRaw : gNode.dependencies) {
            @SuppressWarnings("unchecked")
            SimNode<? super T> parentNode = (SimNode<? super T>) parentRaw.node;
            int pLevel = calcLevel(parentNode, memo, path);
            maxParentLevel = Math.max(maxParentLevel, pLevel);
        }
        int myLevel = maxParentLevel + 1;
        memo.put(node, myLevel);
        path.remove(path.size() - 1);
        return myLevel;
    }
}
