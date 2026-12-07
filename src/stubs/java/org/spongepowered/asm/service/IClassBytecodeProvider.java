package org.spongepowered.asm.service;

import org.objectweb.asm.tree.ClassNode;

import java.io.IOException;

public interface IClassBytecodeProvider {
    ClassNode getClassNode(String name) throws ClassNotFoundException, IOException;
}
