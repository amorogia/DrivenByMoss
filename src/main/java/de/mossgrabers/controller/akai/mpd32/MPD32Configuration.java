// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2017-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.controller.akai.mpd32;

import java.util.List;

import de.mossgrabers.framework.configuration.AbstractConfiguration;
import de.mossgrabers.framework.configuration.ISettingsUI;
import de.mossgrabers.framework.controller.valuechanger.IValueChanger;
import de.mossgrabers.framework.daw.IHost;
import de.mossgrabers.framework.daw.constants.Capability;
import de.mossgrabers.framework.daw.midi.ArpeggiatorMode;


/**
 * The configuration settings for the Akai MPD32.
 *
 * @author J&uuml;rgen Mo&szlig;graber
 */
public class MPD32Configuration extends AbstractConfiguration
{
    /**
     * Constructor.
     *
     * @param host The DAW host
     * @param valueChanger The value changer
     * @param arpeggiatorModes The available arpeggiator modes
     */
    public MPD32Configuration (final IHost host, final IValueChanger valueChanger, final List<ArpeggiatorMode> arpeggiatorModes)
    {
        super (host, valueChanger, arpeggiatorModes);
    }


    /** {@inheritDoc} */
    @Override
    public void init (final ISettingsUI globalSettings, final ISettingsUI documentSettings)
    {
        this.activateExcludeDeactivatedItemsSetting (globalSettings);
        this.activateNoteRepeatSetting (documentSettings);
        // The MPD32 buttons only toggle note repeat and select its period, so pin the arpeggiator
        // octave range to plain repetition instead of the shared extra-octave default
        if (this.host.supports (Capability.NOTE_REPEAT_OCTAVES))
            this.setNoteRepeatOctave (0);
    }
}
