package com.roadmap.m16;

/** Runs local-only network and API demonstrations. */
public class Main {
    public static void main(String[] args) throws Exception {
        NetworkingDemos.TcpUdpDemo.run();
        NetworkingDemos.SocketDemo.run();
        NetworkingDemos.SelectorDemo.run();
        NetworkingDemos.HttpStatusDemo.run();
        NetworkingDemos.TlsDemo.run();
        NetworkingDemos.JsonDemo.run();
        NetworkingDemos.HttpApiDemo.run();
        NetworkingDemos.WebSocketGrpcNote.run();
    }
}
