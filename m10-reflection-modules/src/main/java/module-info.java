module com.roadmap.reflection {
    requires java.logging;
    requires com.roadmap.common;
    exports com.roadmap.m10;
    opens com.roadmap.m10;
    uses com.roadmap.m10.GreetingService;
    provides com.roadmap.m10.GreetingService with com.roadmap.m10.SimpleGreetingService;
}
