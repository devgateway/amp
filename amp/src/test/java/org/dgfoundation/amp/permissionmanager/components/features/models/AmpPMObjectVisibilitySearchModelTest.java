package org.dgfoundation.amp.permissionmanager.components.features.models;

import org.dgfoundation.amp.visibility.AmpObjectVisibility;
import org.digijava.module.aim.dbentity.AmpFeaturesVisibility;
import org.digijava.module.aim.dbentity.AmpFieldsVisibility;
import org.digijava.module.aim.dbentity.AmpModulesVisibility;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class AmpPMObjectVisibilitySearchModelTest {

    @Test
    public void picksTheRightTypeWhenIdsAreShared() {
        List<AmpObjectVisibility> all = Arrays.asList(withId(new AmpFeaturesVisibility()),
                withId(new AmpModulesVisibility()), withId(new AmpFieldsVisibility()));

        for (AmpObjectVisibility expected : all) {
            assertSame(expected, find(all, AmpPMObjectVisibilitySearchModel.getKey(expected)));
        }
    }

    @Test
    public void ignoresMalformedKeys() {
        for (String key : new String[] {null, "", "808", "AmpModulesVisibility-", "AmpModulesVisibility-x",
                "AmpTemplatesVisibility-808", "-808"}) {
            assertNull(find(Arrays.asList(withId(new AmpModulesVisibility())), key), key);
        }
    }

    private static AmpObjectVisibility find(List<AmpObjectVisibility> all, String key) {
        return AmpPMObjectVisibilitySearchModel.findByKey(key, (type, id) -> all.stream()
                .filter(o -> o.getClass() == type && o.getId().equals(id)).findFirst().orElse(null));
    }

    private static AmpObjectVisibility withId(AmpObjectVisibility object) {
        object.setId(808L);
        return object;
    }
}
