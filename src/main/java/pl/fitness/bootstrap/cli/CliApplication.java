package pl.fitness.bootstrap.cli;

public class CliApplication {

    public static void main(String[] args) {
        CliConfiguration configuration = new CliConfiguration();

        configuration.getCliMenu().run();
    }
}
