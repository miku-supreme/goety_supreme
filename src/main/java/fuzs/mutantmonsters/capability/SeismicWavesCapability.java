package fuzs.mutantmonsters.capability;

import fuzs.puzzleslib.api.capability.v2.data.CapabilityComponent;
import java.util.Queue;
import fuzs.mutantmonsters.core.SeismicWave;

public interface SeismicWavesCapability extends CapabilityComponent {
    Queue<SeismicWave> seismicWaves();
}
