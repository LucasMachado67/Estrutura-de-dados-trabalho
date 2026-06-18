package org.example.classes;

import org.example.estruturas.filas.FilaLista;
import org.example.estruturas.pilhas.PilhaLista;
import org.example.ordenacao.Ordenacao;
import org.example.ordenacao.QuickSortOrdenacao;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Scanner;

public class SistemaAtendimento {

    public static void iniciar(){
        Scanner scanner = new Scanner(System.in);
        //Filas de clientes
        FilaLista<RegistroAtendimento> filaPrioritaria = new FilaLista<>();
        FilaLista<RegistroAtendimento> filaNormal = new FilaLista<>();
        //Históricos
        PilhaLista<RegistroAtendimento> pilhaPref = new PilhaLista<>();
        PilhaLista<RegistroAtendimento> pilhaGeral1 = new PilhaLista<>();
        PilhaLista<RegistroAtendimento> pilhaGeral2 = new PilhaLista<>();
        //Guichês para atendimento
        Guiche guichePreferencial = new Guiche(TipoCliente.PRIORITARIO,1);
        Guiche guicheNormal1 = new Guiche(TipoCliente.NORMAL,2);
        Guiche guicheNormal2 = new Guiche(TipoCliente.NORMAL,3);

        int escolhaSwitch = -1;
        boolean sair = false;
        int idCliente = 1;
        // Horário de abertura do banco para simulação
        LocalTime relogioChegadaClientes = LocalTime.of(8, 0);
        // O horário em que cada guichê fica livre para o próximo atendimento
        LocalTime relogioGuichePref = LocalTime.of(8, 0);
        LocalTime relogioGuicheGeral1 = LocalTime.of(8, 0);
        LocalTime relogioGuicheGeral2 = LocalTime.of(8, 0);

        //Controla a alternância dos guichês gerais.
        //True = preferencial.
        boolean priorizarFilaNormalGeral = false;
        while (!sair) {
            System.out.println("""
                            ------------------------------
                            BANCO
                            1 - INSERIR NOVO CLIENTE A FILA
                            2 - CHAMAR PRÓXIMO
                            3 - REGISTROS
                            4 - SAIR
                            ------------------------------
                            """);
            escolhaSwitch = scanner.nextInt();
            switch (escolhaSwitch){
                case 1:
                    System.out.println("Digite 1 para fila preferencial e 2 para fila normal");
                    int escolhaTipoCliente = scanner.nextInt();
                    //Avança o relógio para 3 minutos para cada cliente que chegar
                    relogioChegadaClientes = relogioChegadaClientes.plusMinutes(3);
                    RegistroAtendimento atendimento = new RegistroAtendimento(idCliente, relogioChegadaClientes);
                    idCliente++;
                    if (escolhaTipoCliente == 1){
                        atendimento.setTipoAtendimento(TipoCliente.PRIORITARIO);
                        filaPrioritaria.inserir(atendimento);
                        System.out.println("Cliente adicionado a fila preferencial ás " + relogioChegadaClientes);
                    }else if(escolhaTipoCliente == 2){
                        atendimento.setTipoAtendimento(TipoCliente.NORMAL);
                        filaNormal.inserir(atendimento);
                        System.out.println("Cliente adicionado a fila normal ás " + relogioChegadaClientes);
                    }else {
                        System.out.println("Digito incorreto!");
                        break;
                    }
                    break;
                case 2:
                    System.out.println("""
                            ------------------------------
                            QUAL SERÁ O GUICHE PARA ATENDIMENTO?
                            1 - Guichê Preferencial (ID 1)
                            2 - Guichê Geral 1 (ID 2)
                            3 - Guichê Geral 2 (ID 3)
                            ------------------------------
                            """);
                    int escolhaGuiche = scanner.nextInt();
                    LocalTime horaInicioAtendimento = null;
                    RegistroAtendimento clienteAtendido = null;
                    switch (escolhaGuiche) {
                        case 1:
                            if (!filaPrioritaria.estaVazia()) {
                                clienteAtendido = filaPrioritaria.retirar();
                            } else if (!filaNormal.estaVazia()) {
                                clienteAtendido = filaNormal.retirar();
                            }

                            if (clienteAtendido != null) {
                                //Se isAfter é True, significa que o cliente esperou na fila.
                                horaInicioAtendimento = relogioGuichePref.isAfter(clienteAtendido.getHoraEntrada()) ? relogioGuichePref : clienteAtendido.getHoraEntrada();
                                guichePreferencial.atenderCliente(clienteAtendido, horaInicioAtendimento);
                                guichePreferencial.encerrarAtendimento(pilhaPref);
                                relogioGuichePref = horaInicioAtendimento.plusMinutes(clienteAtendido.getTempoAtendimento());
                                System.out.println("Guichê Preferencial chamou Cliente ID: " + clienteAtendido.getCliente() + " (" + clienteAtendido.getTipoAtendimento() + ")");
                            } else {
                                System.out.println("Nenhum cliente nas filas.");
                            }
                            break;
                        case 2:
                            clienteAtendido = buscarClienteParaGuicheGeral(filaPrioritaria, filaNormal, priorizarFilaNormalGeral);
                            if (clienteAtendido != null) {
                                //Se isAfter é True, significa que o cliente esperou na fila.
                                horaInicioAtendimento = relogioGuicheGeral1.isAfter(clienteAtendido.getHoraEntrada()) ? relogioGuicheGeral1 : clienteAtendido.getHoraEntrada();
                                guicheNormal1.atenderCliente(clienteAtendido, horaInicioAtendimento);
                                guicheNormal1.encerrarAtendimento(pilhaGeral1);
                                relogioGuicheGeral1 = horaInicioAtendimento.plusMinutes(clienteAtendido.getTempoAtendimento());
                                System.out.println("Guichê Geral 1 chamou Cliente ID: " + clienteAtendido.getCliente() + " (" + clienteAtendido.getTipoAtendimento() + ")");
                                priorizarFilaNormalGeral = (clienteAtendido.getTipoAtendimento() == TipoCliente.PRIORITARIO);
                            } else {
                                System.out.println("Nenhum cliente aguardando nas filas.");
                            }
                            break;
                        case 3:
                            clienteAtendido = buscarClienteParaGuicheGeral(filaPrioritaria, filaNormal, priorizarFilaNormalGeral);
                            if (clienteAtendido != null) {
                                //Se isAfter é True, significa que o cliente esperou na fila.
                                horaInicioAtendimento = relogioGuicheGeral2.isAfter(clienteAtendido.getHoraEntrada()) ? relogioGuicheGeral2 : clienteAtendido.getHoraEntrada();
                                guicheNormal2.atenderCliente(clienteAtendido, horaInicioAtendimento);
                                guicheNormal2.encerrarAtendimento(pilhaGeral2);
                                relogioGuicheGeral2 = horaInicioAtendimento.plusMinutes(clienteAtendido.getTempoAtendimento());
                                System.out.println("Guichê Geral 2 chamou Cliente ID: " + clienteAtendido.getCliente() + " (" + clienteAtendido.getTipoAtendimento() + ")");
                                priorizarFilaNormalGeral = (clienteAtendido.getTipoAtendimento() == TipoCliente.PRIORITARIO);
                            } else {
                                System.out.println("Nenhum cliente aguardando nas filas.");
                            }
                            break;
                        default:
                            System.out.println("Guichê inválido.");
                            break;
                    }
                    break;
                case 3:

                    //Quantidade Normal e Preferencial de cada guiche;
                    int[] dadosPref = quantidadeAtendimentoNormalEPref(pilhaPref);
                    int[] dadosGeral1 = quantidadeAtendimentoNormalEPref(pilhaGeral1);
                    int[] dadosGeral2 = quantidadeAtendimentoNormalEPref(pilhaGeral2);

                    //quantidade de atendimentos totais por guichê e tipo de atendimento
                    //int totalGeral1 = totalAtendimentosPorGuiche(pilhaGeral1);
                    int totalPref = dadosPref[0] + dadosPref[1];
                    int totalGeral1 = dadosGeral1[0] + dadosGeral1[1];
                    int totalGeral2 = dadosGeral2[0] + dadosGeral2[1];
                    int totalRegistros = totalPref + totalGeral1 + totalGeral2;
                    //Soma todos os atendimentos normais
                    int globalNormal = dadosPref[0] + dadosGeral1[0] + dadosGeral2[0];
                    //Soma todos os atendimentos Preferenciais
                    int globalPrioritario = dadosPref[1] + dadosGeral1[1] + dadosGeral2[1];
                    //MÉTRICAS
                    double[] temposPref = calcularTemposEsperaNaPilha(pilhaPref);
                    double[] temposGeral1 = calcularTemposEsperaNaPilha(pilhaGeral1);
                    double[] temposGeral2 = calcularTemposEsperaNaPilha(pilhaGeral2);

                    // Consolidando somas e quantidades globais
                    double tempoTotalNormal = temposPref[0] + temposGeral1[0] + temposGeral2[0];
                    double qtdTotalNormal = temposPref[1] + temposGeral1[1] + temposGeral2[1];
                    double tempoTotalPref = temposPref[2] + temposGeral1[2] + temposGeral2[2];
                    double qtdTotalPref = temposPref[3] + temposGeral1[3] + temposGeral2[3];
                    double tempoTotalGeral = tempoTotalNormal + tempoTotalPref;

                    // Calculando as médias de espera
                    double mediaEsperaNormal = (qtdTotalNormal > 0) ? (tempoTotalNormal / qtdTotalNormal) : 0;
                    double mediaEsperaPref = (qtdTotalPref > 0) ? (tempoTotalPref / qtdTotalPref) : 0;
                    double mediaEsperaTotal = (totalRegistros > 0) ? (tempoTotalGeral / totalRegistros) : 0;
                    StringBuilder relatorio = new StringBuilder();
                    relatorio.append("==========================================\n");
                    relatorio.append("       RELATÓRIO DE ATENDIMENTOS BANCO    \n");
                    relatorio.append("==========================================\n");
                    relatorio.append(String.format("TOTAL DE ATENDIMENTOS EFETUADOS: %d\n", totalRegistros));
                    relatorio.append(String.format("  - Clientes Tipo NORMAL: %d\n", globalNormal));
                    relatorio.append(String.format("  - Clientes Tipo PRIORITÁRIO: %d\n", globalPrioritario));
                    relatorio.append("------------------------------------------\n");
                    relatorio.append("MÉTRICAS DE DESEMPENHO (TEMPO DE ESPERA):\n");
                        relatorio.append(String.format("  - Tempo Médio de Espera Total: %.2f minutos\n", mediaEsperaTotal));
                    relatorio.append(String.format("  - Tempo Médio de Espera (NORMAL): %.2f minutos\n", mediaEsperaNormal));
                    relatorio.append(String.format("  - Tempo Médio de Espera (PRIORITÁRIO): %.2f minutos\n", mediaEsperaPref));
                    relatorio.append("------------------------------------------\n");
                    relatorio.append("DETALHAMENTO POR GUICHÊ:\n");
                    relatorio.append(String.format("GUICHÊ PREFERENCIAL (ID 1): %d atendimento(s)\n", totalPref));
                    relatorio.append(String.format("  [Normal: %d | Prioritário: %d]\n", dadosPref[0], dadosPref[1]));
                    relatorio.append(String.format("GUICHÊ GERAL 1 (ID 2): %d atendimento(s)\n", totalGeral1));
                    relatorio.append(String.format("  [Normal: %d | Prioritário: %d]\n", dadosGeral1[0], dadosGeral1[1]));
                    relatorio.append(String.format("GUICHÊ GERAL 2 (ID 3): %d atendimento(s)\n", totalGeral2));
                    relatorio.append(String.format("  [Normal: %d | Prioritário: %d]\n", dadosGeral2[0], dadosGeral2[1]));
                    relatorio.append("==========================================\n");
                    // ORDENAÇÃO POR TEMPO DE ESPERA
                    relatorio.append("RANKING DE ATENDIMENTOS (ORDENADO POR MAIOR TEMPO DE ESPERA):\n");
                    if (totalRegistros > 0) {
                        PilhaLista<RegistroAtendimento>[] todasAsPilhas = new PilhaLista[]{pilhaPref,pilhaGeral1, pilhaGeral2};
                        RegistroAtendimento[] clientesOrdenados = ordenarTempoEspera(totalRegistros, todasAsPilhas);
                        for (int i = 0; i < clientesOrdenados.length; i++) {
                            RegistroAtendimento reg = clientesOrdenados[i];
                            if (reg != null) {
                                long esperaMinutos = Duration.between(reg.getHoraEntrada(), reg.getHoraInicioAtendimento()).toMinutes();
                                relatorio.append(String.format("  %dº - Cliente ID: %d | Tipo: %s | Guichê: %d | Espera: %d min\n",
                                        (i + 1), reg.getCliente(), reg.getTipoAtendimento(), reg.getGuicheAtendido(), esperaMinutos));
                            }
                        }
                    } else {
                        relatorio.append("  Nenhum atendimento registrado para ordenação.\n");
                    }
                    relatorio.append("==========================================\n");
                    // ORDEM CRONOLOGICA
                    relatorio.append("RANKING DE ATENDIMENTOS (ORDEM CRONOLOGICA):\n");
                    if (totalRegistros > 0) {
                        PilhaLista<RegistroAtendimento>[] todasAsPilhas = new PilhaLista[]{pilhaPref, pilhaGeral1, pilhaGeral2};
                        RegistroAtendimento[] clientesCronologicos = ordenarOrdemCronologica(totalRegistros, todasAsPilhas);
                        for (int i = 0; i < clientesCronologicos.length; i++) {
                            RegistroAtendimento reg = clientesCronologicos[i];
                            if (reg != null) {
                                relatorio.append(String.format("  %dº - Cliente ID: %d | Tipo: %s | Guichê: %d | Atendido em: %s\n",
                                        (i + 1), reg.getCliente(), reg.getTipoAtendimento(), reg.getGuicheAtendido(), reg.getHoraInicioAtendimento()));
                            }
                        }
                    } else {
                        relatorio.append("  Nenhum atendimento registrado para ordenação.\n");
                    }
                    relatorio.append("==========================================\n");
                    try (FileWriter fileWriter = new FileWriter("relatorio_atendimentos.txt");
                         PrintWriter printWriter = new PrintWriter(fileWriter)) {

                        printWriter.print(relatorio.toString());
                        printWriter.println("Gerado em: " + LocalDateTime.now());

                        System.out.println("\n[Sucesso] Arquivo 'relatorio_atendimentos.txt' atualizado com as métricas de tempo!");

                    } catch (java.io.IOException e) {
                        System.out.println("[Erro] Não foi possível gerar o arquivo de texto: " + e.getMessage());
                    }
                    break;
                case 4:
                    sair = true;
                    break;
                default:
                    break;
            }
        }
    }

    //Esse método tem que ver se é necessário
    public static int totalAtendimentosPorGuiche(PilhaLista<RegistroAtendimento> pilha){
        PilhaLista<RegistroAtendimento> pilhaAuxiliar = new PilhaLista<>();
        int totalGuiche = 0;
        while (!pilha.estaVazia()){
            RegistroAtendimento atendimento = pilha.pop();
            pilhaAuxiliar.push(atendimento);
            totalGuiche++;
        }

        while (!pilhaAuxiliar.estaVazia()){
            pilha.push(pilhaAuxiliar.pop());
        }
        return totalGuiche;
    }

    public static int[] quantidadeAtendimentoNormalEPref(PilhaLista<RegistroAtendimento> pilha){
        PilhaLista<RegistroAtendimento> pilhaAuxiliar = new PilhaLista<>();
        int totalPreferencial = 0;
        int totalNormal = 0;
        while (!pilha.estaVazia()){
            RegistroAtendimento atendimento = pilha.pop();
            pilhaAuxiliar.push(atendimento);
            if(atendimento.getTipoAtendimento() == TipoCliente.PRIORITARIO){
                totalPreferencial++;
            }else{
                totalNormal++;
            }
        }
        while (!pilhaAuxiliar.estaVazia()){
            pilha.push(pilhaAuxiliar.pop());
        }
        return new int[]{totalNormal, totalPreferencial};
    }
    //Decidir qual será o tipo de atendimento.
    public static RegistroAtendimento buscarClienteParaGuicheGeral(FilaLista<RegistroAtendimento> filaPrioridade,
                                                                   FilaLista<RegistroAtendimento> filaNormal, boolean priorizarNormal) {
        if (priorizarNormal) {
            if (!filaNormal.estaVazia()) {
                return filaNormal.retirar();
            }
            if (!filaPrioridade.estaVazia()) {
                return filaPrioridade.retirar();
            }
        } else {
            if (!filaPrioridade.estaVazia()) {
                return filaPrioridade.retirar();
            }
            if (!filaNormal.estaVazia()) {
                return filaNormal.retirar();
            }
        }
        return null;
    }
    //Calcula o tempo de espera total do guiche do parâmetro entre preferencial e normal,
    //E a quantidade de atendimento em Normal e preferencial do guiche
    public static double[] calcularTemposEsperaNaPilha(PilhaLista<RegistroAtendimento> pilha) {
        PilhaLista<RegistroAtendimento> pilhaAuxiliar = new PilhaLista<>();

        double somaTempoNormal = 0, qtdNormal = 0;
        double somaTempoPref = 0, qtdPref = 0;
        while (!pilha.estaVazia()) {
            RegistroAtendimento atendimento = pilha.pop();
            pilhaAuxiliar.push(atendimento);
            // diferença em minutos entre a entrada e o início do atendimento
            long minutosEspera = Duration.between(atendimento.getHoraEntrada(), atendimento.getHoraInicioAtendimento()).toMinutes();

            if (atendimento.getTipoAtendimento() == TipoCliente.PRIORITARIO) {
                somaTempoPref += minutosEspera;
                qtdPref++;
            } else {
                somaTempoNormal += minutosEspera;
                qtdNormal++;
            }
        }
        while (!pilhaAuxiliar.estaVazia()) {
            pilha.push(pilhaAuxiliar.pop());
        }
        return new double[]{somaTempoNormal, qtdNormal, somaTempoPref, qtdPref};
    }

    public static RegistroAtendimento[] ordenarTempoEspera(int total, PilhaLista<RegistroAtendimento>[] pilhas){
        Ordenacao<RegistroAtendimento> algoritmo = new QuickSortOrdenacao<>();
        RegistroAtendimento[] registros = new RegistroAtendimento[total];
        PilhaLista<RegistroAtendimento> auxiliar = new PilhaLista<>();
        int idx = 0;
        for(int i = 0; i < pilhas.length; i++){
            while(!pilhas[i].estaVazia()){
                RegistroAtendimento atendimento = pilhas[i].pop();
                registros[idx] = atendimento;
                idx++;
                auxiliar.push(atendimento);
            }
            while(!auxiliar.estaVazia()){
                pilhas[i].push(auxiliar.pop());
            }
        }
        //Passando o array para o algoritmo conseguir ordenar
        algoritmo.setInfo(registros);
        algoritmo.ordenar();
        return algoritmo.getInfo();
    }

    public static RegistroAtendimento[] ordenarOrdemCronologica(int total, PilhaLista<RegistroAtendimento>[] pilhas){
        // Ativa a ordenação por horário de atendimento
        RegistroAtendimento.ordenarPorCronologia = true;

        Ordenacao<RegistroAtendimento> algoritmo = new QuickSortOrdenacao<>();
        RegistroAtendimento[] registros = new RegistroAtendimento[total];
        PilhaLista<RegistroAtendimento> auxiliar = new PilhaLista<>();
        int idx = 0;

        for(int i = 0; i < pilhas.length; i++){
            while(!pilhas[i].estaVazia()){
                RegistroAtendimento atendimento = pilhas[i].pop();
                registros[idx] = atendimento;
                idx++;
                auxiliar.push(atendimento);
            }
            while(!auxiliar.estaVazia()){
                pilhas[i].push(auxiliar.pop());
            }
        }

        algoritmo.setInfo(registros);
        algoritmo.ordenar();
        RegistroAtendimento.ordenarPorCronologia = false;
        return algoritmo.getInfo();
    }
}
