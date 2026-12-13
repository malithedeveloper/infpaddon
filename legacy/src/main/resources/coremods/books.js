// Forge 1.13.2 changes another mod's classes only through a coremod like this one. Infinite Portals Port's two book
// checks always answer that the entity is no book, so a book goes through a nether portal like any item and leaves a
// neither portal as it is.
var Opcodes = Java.type('org.objectweb.asm.Opcodes');
var InsnNode = Java.type('org.objectweb.asm.tree.InsnNode');

function initializeCoreMod() {
    return {
        'infiniteportalsfixes_books': {
            'target': {'type': 'CLASS', 'name': 'com.malidev.infiniteportals.flattened.NeitherPortal'},
            'transformer': function (node) {
                for (var i = 0; i < node.methods.size(); i++) {
                    var method = node.methods.get(i);
                    if (method.name === 'throwIn' || method.name === 'beforeTravel') {
                        method.instructions.clear();
                        method.tryCatchBlocks.clear();
                        method.localVariables = null;
                        method.instructions.add(new InsnNode(Opcodes.ICONST_0));
                        method.instructions.add(new InsnNode(Opcodes.IRETURN));
                    }
                }
                return node;
            }
        },
        // Nor is there a box of infinite books: its registration does nothing, and the dimensions that had one get stone there.
        'infiniteportalsfixes_book_box': {
            'target': {'type': 'CLASS', 'name': 'com.malidev.infiniteportals.flattened.SnapshotBlocks'},
            'transformer': function (node) {
                for (var i = 0; i < node.methods.size(); i++) {
                    var method = node.methods.get(i);
                    if (method.name === 'bookBox') {
                        method.instructions.clear();
                        method.tryCatchBlocks.clear();
                        method.localVariables = null;
                        method.instructions.add(new InsnNode(Opcodes.RETURN));
                    }
                }
                return node;
            }
        }
    };
}
