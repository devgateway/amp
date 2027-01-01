/**
 * 
 */
package org.dgfoundation.amp.permissionmanager.components.features.sections;

import org.apache.wicket.ajax.IAjaxIndicatorAware;
import org.apache.wicket.extensions.ajax.markup.html.AjaxIndicatorAppender;
import org.apache.wicket.markup.html.TransparentWebMarkupContainer;
import org.apache.wicket.model.IModel;
import org.dgfoundation.amp.permissionmanager.components.features.models.AmpPMCheckBoxTree;

import javax.swing.tree.TreeModel;

/**
 * @author dan
 *
 */
public class AmpPMTreeVisibilityFieldPermission extends AmpPMBaseTreePanel implements IAjaxIndicatorAware  {

    private AmpPMCheckBoxTree tree;
    private final AjaxIndicatorAppender indicatorAppender = new AjaxIndicatorAppender();
    private TransparentWebMarkupContainer loadingIcon;
    
    public String getAjaxIndicatorMarkupId() {
        return indicatorAppender.getMarkupId();
    }

    /**
     * @param id
     * @param ampTreeVisibilityModel
     * @param string
     */
    public AmpPMTreeVisibilityFieldPermission(String id, IModel<TreeModel> iTreeModel, String fmName) {
        super(id, iTreeModel, fmName);
        
        tree = new AmpPMCheckBoxTree("tree", iTreeModel);
        add(tree);
        
        loadingIcon= new TransparentWebMarkupContainer("loadingIcon");
        loadingIcon.setOutputMarkupId(true);
        loadingIcon.add(indicatorAppender);
        add(loadingIcon);
    }


    /** Shows the tree now held by the model given to the constructor, collapsed. */
    public void refreshTree() {
        tree.collapseAll();
    }

    /* (non-Javadoc)
     * @see org.dgfoundation.amp.permissionmanager.components.features.sections.AmpPMBaseTreePanel#getTree()
     */
    @Override
    protected AmpPMCheckBoxTree getTree() {
        // TODO Auto-generated method stub
        return tree;
    }
    

    /**
     * @param id
     * @param fmName
     */
    public AmpPMTreeVisibilityFieldPermission(String id, String fmName) {
        super(id, fmName);
        // TODO Auto-generated constructor stub
    }

}
