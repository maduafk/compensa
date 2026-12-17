package br.com.maduviana.compensa.transferencias.mensageria;

import java.util.List;
import java.util.UUID;

public record CicloFechado(UUID cicloId, List<UUID> transferencias) {
}
