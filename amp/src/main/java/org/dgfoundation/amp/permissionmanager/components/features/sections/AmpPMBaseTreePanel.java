/**
 * 
 */
package org.dgfoundation.amp.permissionmanager.components.features.sections;

import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.model.IModel;
import org.dgfoundation.amp.onepager.components.AmpComponentPanel;
import org.dgfoundation.amp.permissionmanager.components.features.models.AmpPMCheckBoxTree;

import javax.swing.tree.TreeModel;

/**
 * @author dan
 *
 */
public abstract class AmpPMBaseTreePanel extends AmpComponentPanel {
    
    
    /**
     * @param id
     * @param treeModel
     * @param fmName
     */
    public AmpPMBaseTreePanel(String id, IModel<TreeModel> treeModel, String fmName) {
        super(id, treeModel, fmName);
        
        add(new AjaxLink("expandAll")
            {
                @Override
                public void onClick(AjaxRequestTarget target)
                {
                    getTree().expandAll();
                    target.add(getTree());
                }
            });

            add(new AjaxLink("collapseAll")
            {
                @Override
                public void onClick(AjaxRequestTarget target)
                {
                    getTree().collapseAll();
                    target.add(getTree());
                }
            });
    }

    /**
     * @param id
     * @param fmName
     */
    public AmpPMBaseTreePanel(String id, String fmName) {
        super(id, fmName);
        // TODO Auto-generated constructor stub
    }
    
    
    protected abstract AmpPMCheckBoxTree getTree();

    
}
