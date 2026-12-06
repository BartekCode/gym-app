package pl.fitness.adapter.cli.in;

import java.util.Comparator;
import pl.fitness.application.dto.ClientDetails;

public class ClientLastNameComparator implements Comparator<ClientDetails> {

    @Override
    public int compare(ClientDetails first, ClientDetails second) {
        return first.lastName().compareToIgnoreCase(second.lastName());
    }
}
