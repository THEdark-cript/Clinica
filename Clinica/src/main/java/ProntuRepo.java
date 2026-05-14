import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class ProntuRepo {

    public Prontuario carregueProntuario(String arquivoCsv) throws IOException {
        List<String> linhas = Files.readAllLines(Paths.get(arquivoCsv));

        Prontuario prontuario = null;

        for (int i = 1; i < linhas.size(); i++) { // pula o cabeçalho
            String[] dados = linhas.get(i).split(",");

            String nomePaciente = dados[0].trim();
            if (prontuario == null) {
                prontuario = new Prontuario(nomePaciente);
            }

            // Internação
            if (dados.length > 2 && dados[1] != null && !dados[1].trim().isEmpty() && !dados[2].trim().isEmpty()) {
                String leitoStr = dados[1].trim().toUpperCase();
                TipoLeito tipoLeito = null;
                if (leitoStr.equals("ENFERMARIA")) {
                    tipoLeito = TipoLeito.ENFERMARIA;
                } else if (leitoStr.equals("APARTAMENTO")) {
                    tipoLeito = TipoLeito.APARTAMENTO;
                }
                if (tipoLeito != null) {
                    int qtdeDias = Integer.parseInt(dados[2].trim());
                    prontuario.setInternacao(new Internacao(tipoLeito, qtdeDias));
                }
            }

            // Procedimentos
            if (dados.length > 4 && dados[3] != null && !dados[3].trim().isEmpty() && !dados[4].trim().isEmpty()) {
                String procStr = dados[3].trim().toUpperCase();
                TipoProcedimento tipoProcedimento = null;
                if (procStr.equals("BASICO")) {
                    tipoProcedimento = TipoProcedimento.BASICO;
                } else if (procStr.equals("COMUM")) {
                    tipoProcedimento = TipoProcedimento.COMUM;
                } else if (procStr.equals("AVANCADO")) {
                    tipoProcedimento = TipoProcedimento.AVANCADO;
                }
                if (tipoProcedimento != null) {
                    int qtdeProcedimentos = Integer.parseInt(dados[4].trim());
                    for (int j = 0; j < qtdeProcedimentos; j++) {
                        prontuario.addProcedimento(new Procedimento(tipoProcedimento));
                    }
                }
            }
        }

        return prontuario;
    }

    public void salveProntuario(Prontuario prontuario, String arquivoCsv) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("nome_paciente,tipo_leito,qtde_dias_internacao,tipo_procedimento,qtde_procedimentos\n");

        if (prontuario.getInternacao() != null) {
            sb.append(prontuario.getNomePaciente()).append(",")
              .append(prontuario.getInternacao().getTipoLeito()).append(",")
              .append(prontuario.getInternacao().getQtdeDias()).append(",,\n");
        }

        if (!prontuario.getProcedimentos().isEmpty()) {
            for (TipoProcedimento tipo : TipoProcedimento.values()) {
                long qtd = prontuario.getProcedimentos().stream()
                        .filter(p -> p.getTipoProcedimento() == tipo)
                        .count();
                if (qtd > 0) {
                    sb.append(prontuario.getNomePaciente()).append(",,,")
                      .append(tipo).append(",").append(qtd).append("\n");
                }
            }
        }

        Files.write(Paths.get(arquivoCsv), sb.toString().getBytes());
    }
}
