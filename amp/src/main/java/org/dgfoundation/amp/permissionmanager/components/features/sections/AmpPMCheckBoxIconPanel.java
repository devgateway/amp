/**
 * Copyright (c) 2010 Development Gateway (www.developmentgateway.org)
 *
*/
package org.dgfoundation.amp.permissionmanager.components.features.sections;

import org.apache.wicket.AttributeModifier;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.form.AjaxCheckBox;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.PropertyModel;
import org.dgfoundation.amp.permissionmanager.components.features.models.AmpPMCheckBoxTree;
import org.dgfoundation.amp.permissionmanager.components.features.models.AmpTreeVisibilityModelBean;
import org.dgfoundation.amp.permissionmanager.web.PMUtil;

import javax.swing.tree.DefaultMutableTreeNode;

/**
 * One node of {@link AmpPMCheckBoxTree}: checkbox, name and an icon with the current permissions as tooltip.
 */
public class AmpPMCheckBoxIconPanel extends Panel {

    private static final long serialVersionUID = 1L;

    private static final String INFO_ICON = "/TEMPLATE/ampTemplate/images/info.gif";

    public AmpPMCheckBoxIconPanel(String id, final IModel<DefaultMutableTreeNode> model,
                                  final AmpPMCheckBoxTree tree) {
        super(id, model);
        AmpTreeVisibilityModelBean bean = (AmpTreeVisibilityModelBean) model.getObject().getUserObject();

        add(new AjaxCheckBox("checkbox", new PropertyModel<>(bean, "checked")) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void onUpdate(AjaxRequestTarget target) {
                tree.onNodeCheckUpdated(model.getObject(), target);
            }
        });
        add(new Label("content", bean.getName()));

        WebMarkupContainer infoTip = new WebMarkupContainer("infoTip");
        infoTip.add(new AttributeModifier("src", INFO_ICON));
        infoTip.add(new AttributeModifier("title", getPermissionInfo(bean)));
        add(infoTip);
    }

    protected String getPermissionInfo(AmpTreeVisibilityModelBean bean) {
        return PMUtil.generatePermInfo(bean.getAmpObjectVisibility());
    }
}
