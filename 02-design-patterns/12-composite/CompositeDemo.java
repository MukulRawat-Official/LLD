import java.util.ArrayList;
import java.util.List;

interface FileSystemNode {
    String getName();
    long getSize();
    void listDown(int depth);
}

class File implements FileSystemNode {
    private final String name;
    private final long size;

    File(String name, long size) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("File name cannot be null or blank");
        }
        if (size < 0) {
            throw new IllegalArgumentException("File size cannot be negative");
        }
        this.name = name;
        this.size = size;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public long getSize() {
        return this.size;
    }

    @Override
    public void listDown(int depth) {
        if (depth < 0) {
            throw new IllegalArgumentException("Depth cannot be less than zero");
        }
        String prefixSpace = "  ".repeat(depth);
        System.out.println("%s- %s (%d B)".formatted(prefixSpace, this.name, this.size));
    }
}

class Folder implements FileSystemNode {
    private final List<FileSystemNode> children = new ArrayList<>();
    private final String name;

    Folder(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Folder name cannot be null or blank");
        }
        this.name = name;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public long getSize() {
        long totalSize = 0L;
        for (FileSystemNode child : children) {
            totalSize += child.getSize();
        }
        return totalSize;
    }

    @Override
    public void listDown(int depth) {
        if (depth < 0) {
            throw new IllegalArgumentException("Depth cannot be less than zero");
        }
        String prefixSpace = "  ".repeat(depth);
        System.out.println("%s+ %s/ (%d B)".formatted(prefixSpace, this.name, this.getSize()));

        for (FileSystemNode child : children) {
            child.listDown(depth + 1);
        }
    }

    public void add(FileSystemNode node) {
        if (node == null) {
            throw new IllegalArgumentException("Child node cannot be null");
        }
        if (node == this || (node instanceof Folder && ((Folder) node).containsNode(this))) {
            throw new IllegalArgumentException("Cycle detected: cannot add folder into itself or its descendant");
        }
        if (children.contains(node)) {
            throw new IllegalArgumentException("Folder already contains this child");
        }
        children.add(node);
    }

    public void remove(FileSystemNode node) {
        if (node == null) {
            throw new IllegalArgumentException("Child node cannot be null");
        }
        if (!children.contains(node)) {
            throw new IllegalArgumentException("Folder does not contain this child");
        }
        children.remove(node);
    }

    private boolean containsNode(FileSystemNode target) {
        for (FileSystemNode child : children) {
            if (child == target) {
                return true;
            }
            if (child instanceof Folder && ((Folder) child).containsNode(target)) {
                return true;
            }
        }
        return false;
    }
}

public class CompositeDemo {
    public static void main(String[] args) {
        Folder root = new Folder("root");
        File resume = new File("resume.pdf", 120);

        Folder docs = new Folder("docs");
        File spec = new File("spec.md", 80);

        Folder specs = new Folder("specs");
        File design = new File("design.pdf", 300);

        Folder empty = new Folder("empty");

        specs.add(design);
        docs.add(spec);
        docs.add(specs);

        root.add(resume);
        root.add(docs);
        root.add(empty);

        // Polymorphic traversal via FileSystemNode (zero instanceof in client)
        FileSystemNode rootNode = root;
        FileSystemNode docsNode = docs;
        FileSystemNode specsNode = specs;
        FileSystemNode emptyNode = empty;
        FileSystemNode resumeNode = resume;

        assert resumeNode.getSize() == 120 : "Expected resume size 120";
        assert emptyNode.getSize() == 0 : "Expected empty folder size 0";
        assert specsNode.getSize() == 300 : "Expected specs folder size 300";
        assert docsNode.getSize() == 380 : "Expected docs folder size 380";
        assert rootNode.getSize() == 500 : "Expected root folder size 500";

        System.out.println("=== Initial 3-Level Tree ===");
        rootNode.listDown(0);

        // Dynamic removal of nested subtree
        docs.remove(specs);
        assert docsNode.getSize() == 80 : "Expected docs size 80 after removing specs";
        assert rootNode.getSize() == 200 : "Expected root size 200 after removing specs";

        System.out.println("\n=== After Removing specs/ ===");
        rootNode.listDown(0);

        // Defensive validation checks
        assertThrows(() -> new File("  ", 10), "Blank file name");
        assertThrows(() -> new File("bad.txt", -1), "Negative file size");
        assertThrows(() -> new Folder(null), "Null folder name");
        assertThrows(() -> root.add(null), "Null child");
        assertThrows(() -> docs.add(docs), "Direct self-cycle");
        assertThrows(() -> docs.add(root), "Indirect ancestor-cycle");

        System.out.println("\nAll assertions and defensive guard checks PASSED.");
    }

    private static void assertThrows(Runnable action, String label) {
        try {
            action.run();
            throw new AssertionError("Expected IllegalArgumentException for: " + label);
        } catch (IllegalArgumentException expected) {
            System.out.println("Guard PASS [" + label + "]: " + expected.getMessage());
        }
    }
}
