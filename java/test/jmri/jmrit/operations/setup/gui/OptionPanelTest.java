package jmri.jmrit.operations.setup.gui;

import jmri.jmrit.operations.OperationsTestCase;
import jmri.jmrit.operations.setup.Setup;

import org.junit.Assert;
import org.junit.jupiter.api.*;

/**
 *
 * @author Paul Bender Copyright (C) 2017
 */
public class OptionPanelTest extends OperationsTestCase {

    @Test
    public void testCTor() {
        OptionPanel t = new OptionPanel();
        Assert.assertNotNull("exists",t);
    }

    @Test
    public void testPrioritizeOutbound() {
        Setup.setBuildAggressive(true);
        OptionPanel t = new OptionPanel();
        Assert.assertFalse("default", t.prioritizeOutboundCheckBox.isSelected());
        Assert.assertTrue("aggressive mode", t.prioritizeOutboundCheckBox.isEnabled());
        Assert.assertFalse("no changes", t.isDirty());

        t.prioritizeOutboundCheckBox.setSelected(true);
        Assert.assertTrue("option changed", t.isDirty());
        t.savePreferences();
        Assert.assertTrue("option saved", Setup.isPrioritizeOutboundEnabled());
        Assert.assertFalse("changes saved", t.isDirty());
        Assert.assertTrue("option loaded", new OptionPanel().prioritizeOutboundCheckBox.isSelected());

        // only used by a multiple pass build
        Setup.setBuildAggressive(false);
        Assert.assertFalse("normal mode", new OptionPanel().prioritizeOutboundCheckBox.isEnabled());
    }

    @Test
    public void testPrioritizeAlternate() {
        OptionPanel t = new OptionPanel();
        Assert.assertFalse("default", t.prioritizeAlternateCheckBox.isSelected());
        Assert.assertTrue("normal mode", t.prioritizeAlternateCheckBox.isEnabled());
        Assert.assertFalse("no changes", t.isDirty());

        t.prioritizeAlternateCheckBox.setSelected(true);
        Assert.assertTrue("option changed", t.isDirty());
        t.savePreferences();
        Assert.assertTrue("option saved", Setup.isPrioritizeAlternateEnabled());
        Assert.assertFalse("changes saved", t.isDirty());
        Assert.assertTrue("option loaded", new OptionPanel().prioritizeAlternateCheckBox.isSelected());
    }

    @Test
    public void testPreventSameScheduleMoves() {
        OptionPanel t = new OptionPanel();
        Assert.assertFalse("default", t.preventSameScheduleCheckBox.isSelected());

        t.preventSameScheduleCheckBox.setSelected(true);
        Assert.assertTrue("option changed", t.isDirty());
        t.savePreferences();
        Assert.assertTrue("option saved", Setup.isPreventSameScheduleMovesEnabled());
        Assert.assertTrue("option loaded", new OptionPanel().preventSameScheduleCheckBox.isSelected());
    }

    @Test
    public void testStagingTryNextTrack() {
        OptionPanel t = new OptionPanel();
        Assert.assertFalse("default", t.tryNextStagingTrackCheckBox.isSelected());
        Assert.assertFalse("no changes", t.isDirty());

        t.tryNextStagingTrackCheckBox.setSelected(true);
        Assert.assertTrue("option changed", t.isDirty());
        t.savePreferences();
        Assert.assertTrue("option saved", Setup.isStagingTryNextTrackEnabled());
        Assert.assertFalse("changes saved", t.isDirty());
        Assert.assertTrue("option loaded", new OptionPanel().tryNextStagingTrackCheckBox.isSelected());
    }

    // private static final Logger log = LoggerFactory.getLogger(OptionPanelTest.class);

}
