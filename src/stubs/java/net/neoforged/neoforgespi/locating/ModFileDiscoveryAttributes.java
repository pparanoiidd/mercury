package net.neoforged.neoforgespi.locating;

public final class ModFileDiscoveryAttributes {
    public static final ModFileDiscoveryAttributes DEFAULT = new ModFileDiscoveryAttributes();

    public ModFileDiscoveryAttributes withLocator(IModFileCandidateLocator locator) {
        return this;
    }
}
