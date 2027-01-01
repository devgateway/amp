/**
 * Copyright (c) 2010 Development Gateway (www.developmentgateway.org)
 *
*/
package org.dgfoundation.amp.permissionmanager.components.features.models;

import org.apache.wicket.Component;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.extensions.markup.html.repeater.tree.NestedTree;
import org.apache.wicket.extensions.markup.html.repeater.tree.theme.WindowsTheme;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.dgfoundation.amp.permissionmanager.components.features.sections.AmpPMCheckBoxIconPanel;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeModel;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;

/**
 * A tree with a checkbox per node. Ticking or unticking a node does the same to everything below it.
 *
 * @author dan
 */
public class AmpPMCheckBoxTree extends NestedTree<DefaultMutableTreeNode> {

    private static final long serialVersionUID = 1L;

    public AmpPMCheckBoxTree(String id, IModel<TreeModel> treeModel) {
        super(id, new AmpPMTreeProvider(treeModel), new Model<>(new HashSet<DefaultMutableTreeNode>()));
        setOutputMarkupId(true);
        add(new WindowsTheme());
    }

    @Override
    protected Component newContentComponent(String id, IModel<DefaultMutableTreeNode> model) {
        return new AmpPMCheckBoxIconPanel(id, model, this);
    }

    /** Called after the checkbox of the given node was updated by the user. */
    public void onNodeCheckUpdated(DefaultMutableTreeNode node, AjaxRequestTarget target) {
        setCheckedBelow(node, ((AmpTreeVisibilityModelBean) node.getUserObject()).getChecked());
        updateBranch(node, target);
    }

    static void setCheckedBelow(DefaultMutableTreeNode node, Boolean checked) {
        for (Object child : Collections.list(node.children())) {
            DefaultMutableTreeNode childNode = (DefaultMutableTreeNode) child;
            ((AmpTreeVisibilityModelBean) childNode.getUserObject()).setChecked(checked);
            setCheckedBelow(childNode, checked);
        }
    }

    public void expandAll() {
        HashSet<DefaultMutableTreeNode> expanded = new HashSet<>();
        Enumeration<?> nodes = ((AmpPMTreeProvider) getProvider()).getRoot().depthFirstEnumeration();
        while (nodes.hasMoreElements()) {
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) nodes.nextElement();
            if (!node.isLeaf()) {
                expanded.add(node);
            }
        }
        setModelObject(expanded);
    }

    public void collapseAll() {
        setModelObject(new HashSet<>());
    }
}
