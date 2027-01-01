package org.dgfoundation.amp.onepager.components;

import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.util.SetModel;
import org.apache.wicket.util.tester.WicketTester;
import org.dgfoundation.amp.onepager.OnePagerUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Rows of the activity form (funding, contacts, locations...) are list items, addressed by position when removed. */
public class ListEditorTest {

    private WicketTester tester;
    private IModel<Set<String>> model;
    private ListEditor<String> editor;

    @BeforeEach
    public void setUp() {
        tester = new WicketTester();
        model = new SetModel<>(new LinkedHashSet<>(List.of("a", "b", "c", "d")));
        editor = new ListEditor<String>("list", model) {
            @Override
            protected void onPopulateItem(ListItem<String> item) {
                item.add(new Label("label", item.getModel()));
            }
        };
        tester.startComponentInPage(editor, org.apache.wicket.markup.Markup.of(
                "<div wicket:id='list'><span wicket:id='label'></span></div>"));
    }

    @AfterEach
    public void tearDown() {
        tester.destroy();
    }

    @Test
    public void rowsCanBeRemovedOneAfterAnother() {
        removeRow(1);
        assertEquals(List.of("a", "c", "d"), rows());
        removeRow(0);
        assertEquals(List.of("c", "d"), rows());
        removeRow(1);
        assertEquals(List.of("c"), rows());
        assertEquals(Set.of("c"), model.getObject());
    }

    @Test
    public void addedRowGoesLastAfterARemoval() {
        removeRow(0);
        editor.addItem("e");
        assertEquals(List.of("b", "c", "d", "e"), rows());
    }

    @Test
    public void childAtRejectsAnUnknownPosition() {
        assertThrows(IndexOutOfBoundsException.class, () -> OnePagerUtil.childAt(editor, 4));
    }

    /** The same steps as {@link ListEditorRemoveButton}, which needs the session of a signed-in user. */
    private void removeRow(int position) {
        ListItem<?> row = (ListItem<?>) OnePagerUtil.childAt(editor, position);
        int index = row.getIndex();
        for (int i = index + 1; i < editor.size(); i++) {
            ListItem<?> next = (ListItem<?>) OnePagerUtil.childAt(editor, i);
            next.setIndex(next.getIndex() - 1);
        }
        editor.items.remove(index);
        editor.updateModel();
        editor.remove(row);
    }

    private List<String> rows() {
        List<String> rows = new ArrayList<>();
        for (int i = 0; i < editor.size(); i++) {
            ListItem<?> row = (ListItem<?>) OnePagerUtil.childAt(editor, i);
            assertEquals(i, row.getIndex());
            rows.add((String) row.getModelObject());
        }
        return rows;
    }
}
