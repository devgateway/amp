package org.dgfoundation.amp.permissionmanager.components.features.models;

import org.apache.wicket.extensions.markup.html.repeater.tree.ITreeProvider;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeModel;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;

/**
 * Feeds the field tree of the permission manager. The tree model is read from the given model on every call, so
 * replacing the tree model's object is enough to show another tree.
 */
public class AmpPMTreeProvider implements ITreeProvider<DefaultMutableTreeNode> {

    private static final long serialVersionUID = 1L;

    private final IModel<TreeModel> treeModel;

    public AmpPMTreeProvider(IModel<TreeModel> treeModel) {
        this.treeModel = treeModel;
    }

    public DefaultMutableTreeNode getRoot() {
        return (DefaultMutableTreeNode) treeModel.getObject().getRoot();
    }

    @Override
    public Iterator<DefaultMutableTreeNode> getRoots() {
        return List.of(getRoot()).iterator();
    }

    @Override
    public boolean hasChildren(DefaultMutableTreeNode node) {
        return !node.isLeaf();
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Iterator<DefaultMutableTreeNode> getChildren(DefaultMutableTreeNode node) {
        Enumeration<DefaultMutableTreeNode> children = (Enumeration) node.children();
        return Collections.list(children).iterator();
    }

    @Override
    public IModel<DefaultMutableTreeNode> model(DefaultMutableTreeNode node) {
        return Model.of(node);
    }

    @Override
    public void detach() {
        treeModel.detach();
    }
}
