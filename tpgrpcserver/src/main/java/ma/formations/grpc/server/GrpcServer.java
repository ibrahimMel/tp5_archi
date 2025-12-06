package ma.formations.grpc.server;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import java.io.IOException;
import ma.formations.grpc.service.CalculatorService;

public class GrpcServer {

  public static void main(String[] args) throws IOException, InterruptedException {
    Server server = ServerBuilder.forPort(9999)
        .addService(new CalculatorService())
        .build()
        .start();

    System.out.println("serveur gRPC démarré : http://localhost:9999");

    Runtime.getRuntime().addShutdownHook(new Thread(server::shutdown));
    server.awaitTermination();
  }
}
