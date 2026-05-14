import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ProntuarioRelatorio {
    private final Prontuario prontuario;

    public ProntuarioRelatorio(Prontuario prontuario) {
        this.prontuario = prontuario;
    }

    public String gerar() {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

        StringBuilder sb = new StringBuilder();
        sb.append("----------------------------------------------------------------------------------------------");

        double valorDiarias = 0.0;
        Internacao internacao = prontuario.getInternacao();
        if (internacao != null) {
            valorDiarias = internacao.getTipoLeito().calcularValor(internacao.getQtdeDias());
        }

        Set<Procedimento> procedimentos = prontuario.getProcedimentos();
        double valorProcedimentos = procedimentos.stream()
                .mapToDouble(p -> p.getTipoProcedimento().getValor())
                .sum();

        Map<TipoProcedimento, Long> agrupados = procedimentos.stream()
                .collect(Collectors.groupingBy(Procedimento::getTipoProcedimento, Collectors.counting()));

        sb.append("\nA conta do(a) paciente ").append(prontuario.getNomePaciente())
          .append(" tem valor total de __ ").append(formatter.format(valorDiarias + valorProcedimentos).replace("R$ ", "R$")).append(" __")
          .append("\n\nConforme os detalhes abaixo:\n");

        if (internacao != null) {
            sb.append("\nValor Total Diárias:\t\t\t").append(formatter.format(valorDiarias).replace("R$ ", "R$"))
              .append("\n\t\t\t\t").append(internacao.getQtdeDias()).append(" diária")
              .append(internacao.getQtdeDias() > 1 ? "s" : "")
              .append(" em ").append(internacao.getTipoLeito() == TipoLeito.APARTAMENTO ? "apartamento" : "enfermaria");
        }

        if (!procedimentos.isEmpty()) {
            // Se há internação, coloca linha em branco antes dos procedimentos
            if (internacao != null) {
                sb.append("\n\nValor Total Procedimentos:\t\t");
            } else {
                sb.append("\nValor Total Procedimentos:\t\t");
            }
            sb.append(formatter.format(valorProcedimentos).replace("R$ ", "R$"));

            if (agrupados.containsKey(TipoProcedimento.BASICO)) {
                long qtd = agrupados.get(TipoProcedimento.BASICO);
                sb.append("\n\t\t\t\t").append(qtd).append(" procedimento").append(qtd > 1 ? "s" : "").append(" básico");
            }
            if (agrupados.containsKey(TipoProcedimento.COMUM)) {
                long qtd = agrupados.get(TipoProcedimento.COMUM);
                sb.append("\n\t\t\t\t").append(qtd).append(qtd > 1 ? " procedimentos comuns" : " procedimento comum");
            }
            if (agrupados.containsKey(TipoProcedimento.AVANCADO)) {
                long qtd = agrupados.get(TipoProcedimento.AVANCADO);
                sb.append("\n\t\t\t\t").append(qtd).append(" procedimento").append(qtd > 1 ? "s" : "").append(" avançado");
            }
        }

        sb.append("\n\nVolte sempre, a casa é sua!");
        sb.append("\n----------------------------------------------------------------------------------------------");

        return sb.toString();
    }
}
