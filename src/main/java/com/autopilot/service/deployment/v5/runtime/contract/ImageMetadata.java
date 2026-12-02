package com.autopilot.service.deployment.v5.runtime.contract;

public final class ImageMetadata {
    private final String imageName;
    private final long size;
    private final String architecture;
    private final String os;

    public ImageMetadata(String imageName, long size, String architecture, String os) {
        this.imageName = imageName;
        this.size = size;
        this.architecture = architecture;
        this.os = os;
    }

    public String getImageName() { return imageName; }
    public long getSize() { return size; }
    public String getArchitecture() { return architecture; }
    public String getOs() { return os; }

    @Override
    public String toString() {
        return "ImageMetadata{" +
                "imageName='" + imageName + '\'' +
                ", size=" + size +
                ", architecture='" + architecture + '\'' +
                ", os='" + os + '\'' +
                '}';
    }
}
