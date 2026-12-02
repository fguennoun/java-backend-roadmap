package com.roadmap.m14;

/** Entry point that runs the version-by-version language demonstrations. */
public class Main {
    public static void main(String[] args) throws Exception {
        FeaturesByVersion.Java8.run();
        FeaturesByVersion.Java9.run();
        FeaturesByVersion.Java10.run();
        FeaturesByVersion.Java11.run();
        FeaturesByVersion.Java14.run();
        FeaturesByVersion.Java15.run();
        FeaturesByVersion.Java16.run();
        FeaturesByVersion.Java17.run();
        FeaturesByVersion.Java21.run();
        FeaturesByVersion.Java25Note.run();
    }
}
