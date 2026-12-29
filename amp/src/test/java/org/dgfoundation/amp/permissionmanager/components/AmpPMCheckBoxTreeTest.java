package org.dgfoundation.amp.permissionmanager.components;

import org.apache.wicket.Component;
import org.apache.wicket.ajax.markup.html.form.AjaxCheckBox;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.WicketTester;
import org.dgfoundation.amp.permissionmanager.components.features.models.AmpPMCheckBoxTree;
import org.dgfoundation.amp.permissionmanager.components.features.models.AmpTreeVisibilityModelBean;
import org.dgfoundation.amp.permissionmanager.components.features.sections.AmpPMCheckBoxIconPanel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeModel;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AmpPMCheckBoxTreeTest {

    private WicketTester tester;
    private DefaultMutableTreeNode root;
    private DefaultMutableTreeNode funding;
    private DefaultMutableTreeNode amount;
    private DefaultMutableTreeNode title;
    private IModel<TreeModel> treeModel;
    private AmpPMCheckBoxTree tree;

    @BeforeEach
    public void setUp() {
        tester = new WicketTester();
        root = node("Activity Form");
        funding = node("Funding");
        amount = node("Amount");
        title = node("Title");
        root.add(funding);
        funding.add(amount);
        root.add(title);
        treeModel = modelOf(root);
        tree = new AmpPMCheckBoxTree("tree", treeModel) {
            @Override
            protected Component newContentComponent(String id, IModel<DefaultMutableTreeNode> model) {
                return new AmpPMCheckBoxIconPanel(id, model, this) {
                    @Override
                    protected String getPermissionInfo(AmpTreeVisibilityModelBean bean) {
                        return "";
                    }
                };
            }
        };
        tester.startComponentInPage(tree);
    }

    @AfterEach
    public void tearDown() {
        tester.destroy();
    }

    @Test
    public void startsCollapsed() {
        assertEquals(List.of("Activity Form"), shownNodes());
    }

    @Test
    public void expandsAndCollapses() {
        tree.expandAll();
        tester.startPage(tester.getLastRenderedPage());
        assertEquals(List.of("Activity Form", "Funding", "Amount", "Title"), shownNodes());

        tree.collapseAll();
        tester.startPage(tester.getLastRenderedPage());
        assertEquals(List.of("Activity Form"), shownNodes());
    }

    @Test
    public void tickingANodeTicksEverythingBelowIt() {
        tree.expandAll();
        tester.startPage(tester.getLastRenderedPage());

        tick("Funding", true);
        assertTrue(checked(funding));
        assertTrue(checked(amount));
        assertFalse(checked(root));
        assertFalse(checked(title));

        tick("Funding", false);
        assertFalse(checked(funding));
        assertFalse(checked(amount));
    }

    @Test
    public void showsTheTreeOfTheModel() {
        treeModel.setObject(new DefaultTreeModel(node("Budget")));
        tree.collapseAll();
        tester.startPage(tester.getLastRenderedPage());
        assertEquals(List.of("Budget"), shownNodes());
    }

    private void tick(String name, boolean value) {
        AjaxCheckBox checkBox = (AjaxCheckBox) panelOf(name).get("checkbox");
        tester.getRequest().getPostParameters().setParameterValue(checkBox.getInputName(), value ? "on" : "");
        tester.executeAjaxEvent(checkBox, "click");
        tester.assertNoErrorMessage();
    }

    private AmpPMCheckBoxIconPanel panelOf(String name) {
        return tree.visitChildren(AmpPMCheckBoxIconPanel.class, (Component panel, org.apache.wicket.util.visit.IVisit<AmpPMCheckBoxIconPanel> visit) -> {
            if (name.equals(panel.get("content").getDefaultModelObject())) {
                visit.stop((AmpPMCheckBoxIconPanel) panel);
            }
        });
    }

    private List<String> shownNodes() {
        List<String> names = new ArrayList<>();
        tree.visitChildren(AmpPMCheckBoxIconPanel.class, (panel, visit) ->
                names.add((String) ((Label) panel.get("content")).getDefaultModelObject()));
        return names;
    }

    private static boolean checked(DefaultMutableTreeNode node) {
        return ((AmpTreeVisibilityModelBean) node.getUserObject()).getChecked();
    }

    private static DefaultMutableTreeNode node(String name) {
        return new DefaultMutableTreeNode(new AmpTreeVisibilityModelBean(name, null));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static IModel<TreeModel> modelOf(DefaultMutableTreeNode root) {
        return new Model((Serializable) new DefaultTreeModel(root));
    }
}
