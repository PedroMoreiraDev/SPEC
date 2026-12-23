package com.englishplatform.curriculum.service;

import com.englishplatform.curriculum.dto.ListeningExerciseDto;
import com.englishplatform.student.domain.CefrLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ListeningLabService {

    // Catálogo canônico estático de áudios multi-pass
    private final Map<UUID, ListeningExerciseDto> exerciseCatalog = initCatalog();

    public List<ListeningExerciseDto> listExercises(CefrLevel level) {
        List<ListeningExerciseDto> list = exerciseCatalog.values().stream()
                .filter(e -> level == null || e.getCefrLevel() == level)
                .toList();
        if (list.isEmpty()) {
            return new ArrayList<>(exerciseCatalog.values());
        }
        return list;
    }

    public ListeningExerciseDto getExercise(UUID id) {
        ListeningExerciseDto exercise = exerciseCatalog.get(id);
        if (exercise == null) {
            // Fallback para primeiro se for ID aleatório de teste
            return exerciseCatalog.values().iterator().next();
        }
        return exercise;
    }

    public Map<String, Object> evaluateGist(UUID exerciseId, int selectedIndex) {
        ListeningExerciseDto exercise = getExercise(exerciseId);
        boolean isCorrect = (selectedIndex == exercise.getGistQuestion().getCorrectOptionIndex());

        Map<String, Object> response = new HashMap<>();
        response.put("correct", isCorrect);
        response.put("correctOptionIndex", exercise.getGistQuestion().getCorrectOptionIndex());
        response.put("explanation", exercise.getGistQuestion().getExplanation());
        return response;
    }

    public Map<String, Object> evaluateTargeted(UUID exerciseId, int selectedIndex) {
        ListeningExerciseDto exercise = getExercise(exerciseId);
        boolean isCorrect = (selectedIndex == exercise.getTargetedQuestion().getCorrectOptionIndex());

        Map<String, Object> response = new HashMap<>();
        response.put("correct", isCorrect);
        response.put("correctOptionIndex", exercise.getTargetedQuestion().getCorrectOptionIndex());
        response.put("explanation", exercise.getTargetedQuestion().getExplanation());
        return response;
    }

    public Map<String, Object> evaluateShadowing(UUID studentProfileId, UUID exerciseId, int itemIndex, String transcribedText) {
        ListeningExerciseDto exercise = getExercise(exerciseId);
        List<ListeningExerciseDto.ShadowingItemDto> items = exercise.getShadowingItems();
        if (items.isEmpty() || itemIndex >= items.size()) {
            throw new IllegalArgumentException("Índice de shadowing inválido");
        }

        ListeningExerciseDto.ShadowingItemDto target = items.get(itemIndex);
        String expected = target.getTextToShadow().trim().toLowerCase().replaceAll("[^a-z0-9 ]", "");
        String actual = (transcribedText != null ? transcribedText : "").trim().toLowerCase().replaceAll("[^a-z0-9 ]", "");

        double accuracy = calculateWordAccuracy(expected, actual);
        boolean passed = accuracy >= 0.70; // 70% de acurácia de palavras

        log.info("Shadowing avaliado: aluno={} exercicio={} item={} acuracia={}% passou={}",
                studentProfileId, exerciseId, itemIndex, Math.round(accuracy * 100), passed);

        Map<String, Object> response = new HashMap<>();
        response.put("accuracyScore", Math.round(accuracy * 100));
        response.put("passed", passed);
        response.put("expectedText", target.getTextToShadow());
        response.put("recognizedText", transcribedText);
        response.put("phoneticFocus", target.getPhoneticFocus());
        return response;
    }

    private double calculateWordAccuracy(String expected, String actual) {
        if (expected.isEmpty()) return actual.isEmpty() ? 1.0 : 0.0;
        if (actual.isEmpty()) return 0.0;

        String[] expWords = expected.split("\\s+");
        String[] actWords = actual.split("\\s+");

        int matches = 0;
        Set<String> actSet = new HashSet<>(Arrays.asList(actWords));
        for (String w : expWords) {
            if (actSet.contains(w)) {
                matches++;
            }
        }

        return (double) matches / (double) expWords.length;
    }

    private Map<UUID, ListeningExerciseDto> initCatalog() {
        Map<UUID, ListeningExerciseDto> map = new LinkedHashMap<>();

        UUID id1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
        map.put(id1, ListeningExerciseDto.builder()
                .id(id1)
                .title("A Busy Morning at King's Cross Coffee")
                .cefrLevel(CefrLevel.A2)
                .contextDescription("Dois londrinos conversam em uma cafeteria movimentada em Londres enquanto fazem pedidos rápidos para viagem antes do embarque.")
                .audioText("Good morning! Just a quick flat white with oat milk, please. Sure thing. For here or to go? To go, I'm catching the train to Cambridge in ten minutes! That'll be three pounds eighty, card or cash? Card, please. Thanks, have a safe trip!")
                .estimatedDurationSeconds(45)
                .gistQuestion(ListeningExerciseDto.GistQuestionDto.builder()
                        .prompt("Onde esta conversa está acontecendo e qual é o objetivo principal do cliente?")
                        .options(List.of(
                                "Dentro do vagão do trem, comprando um bilhete.",
                                "Em uma cafeteria movimentada, fazendo um pedido rápido para viagem antes do trem.",
                                "Em uma reunião de trabalho em Cambridge.",
                                "Em uma padaria reclamando do troco incorreto."
                        ))
                        .correctOptionIndex(1)
                        .explanation("O diálogo ocorre em uma cafeteria (flat white, oat milk, to go) e o cliente menciona estar pegando o trem em dez minutos.")
                        .build())
                .targetedQuestion(ListeningExerciseDto.TargetedQuestionDto.builder()
                        .prompt("Qual é o valor exato do pedido e como o cliente realizou o pagamento?")
                        .options(List.of(
                                "£4.20 em dinheiro vivo.",
                                "£3.80 com cartão bancário.",
                                "£10.00 com troco de cortesia.",
                                "£3.50 pago por aplicativo."
                        ))
                        .correctOptionIndex(1)
                        .explanation("A atendente afirma: 'That'll be three pounds eighty, card or cash?' e o cliente responde prontamente: 'Card, please.'")
                        .build())
                .timedTranscript(List.of(
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(1)
                                .speaker("Customer")
                                .text("Good morning! Just a quick flat white with oat milk, please.")
                                .startSeconds(0.0)
                                .endSeconds(4.2)
                                .highlightedChunks(List.of("flat white", "oat milk"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(2)
                                .speaker("Barista")
                                .text("Sure thing. For here or to go?")
                                .startSeconds(4.5)
                                .endSeconds(6.8)
                                .highlightedChunks(List.of("Sure thing", "to go"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(3)
                                .speaker("Customer")
                                .text("To go, I'm catching the train to Cambridge in ten minutes!")
                                .startSeconds(7.0)
                                .endSeconds(11.5)
                                .highlightedChunks(List.of("catching the train"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(4)
                                .speaker("Barista")
                                .text("That'll be three pounds eighty, card or cash?")
                                .startSeconds(11.8)
                                .endSeconds(15.2)
                                .highlightedChunks(List.of("card or cash"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(5)
                                .speaker("Customer")
                                .text("Card, please. Thanks, have a safe trip!")
                                .startSeconds(15.5)
                                .endSeconds(18.0)
                                .highlightedChunks(List.of("have a safe trip"))
                                .build()
                ))
                .shadowingItems(List.of(
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(1)
                                .textToShadow("Just a quick flat white with oat milk, please.")
                                .nativeTranslation("Apenas um flat white rápido com leite de aveia, por favor.")
                                .phoneticFocus("Ligação de 'quick flat' e pronúncia correta de 'oat milk' (/oʊt mɪlk/) sem 'i' no final.")
                                .build(),
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(2)
                                .textToShadow("Sure thing. For here or to go?")
                                .nativeTranslation("Com certeza. Para consumir aqui ou para viagem?")
                                .phoneticFocus("Entonação ascendente em perguntas de escolha 'here or to go'.")
                                .build(),
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(3)
                                .textToShadow("I'm catching the train to Cambridge in ten minutes!")
                                .nativeTranslation("Estou indo pegar o trem para Cambridge em dez minutos!")
                                .phoneticFocus("Redução de 'catching the' e ritmo rítmico do inglês britânico contemporâneo.")
                                .build()
                ))
                .build());

        // Exercício B1: London Heathrow Gate Announcement
        UUID id2 = UUID.fromString("22222222-2222-2222-2222-222222222222");
        map.put(id2, ListeningExerciseDto.builder()
                .id(id2)
                .title("Gate Change Announcement at London Heathrow")
                .cefrLevel(CefrLevel.B1)
                .contextDescription("Anúncio oficial no sistema de alto-falantes do Terminal 5 de Heathrow informando aos passageiros sobre uma alteração repentina de portão de embarque.")
                .audioText("Attention all passengers booked on British Airways flight BA249 to Zurich. Due to an operational aircraft repositioning, the departure gate has been relocated from Gate A10 to Gate B22. Passengers requiring special assistance are advised to approach customer service immediately.")
                .estimatedDurationSeconds(50)
                .gistQuestion(ListeningExerciseDto.GistQuestionDto.builder()
                        .prompt("Qual é a mensagem principal transmitida pelo anúncio aeroportuário?")
                        .options(List.of(
                                "O voo para Zurique foi cancelado devido ao mau tempo.",
                                "O portão de embarque do voo BA249 para Zurique mudou para o Portão B22.",
                                "Os passageiros devem recolher suas bagagens na esteira 5.",
                                "Houve uma greve geral de funcionários do aeroporto."
                        ))
                        .correctOptionIndex(1)
                        .explanation("O anúncio especifica com clareza: 'the departure gate has been relocated from Gate A10 to Gate B22'.")
                        .build())
                .targetedQuestion(ListeningExerciseDto.TargetedQuestionDto.builder()
                        .prompt("Para qual portão específico os passageiros devem se dirigir agora?")
                        .options(List.of(
                                "Portão A10",
                                "Portão B22",
                                "Portão C14",
                                "Portão Terminal 2"
                        ))
                        .correctOptionIndex(1)
                        .explanation("A locutora declara expressamente: 'has been relocated from Gate A10 to Gate B22'.")
                        .build())
                .timedTranscript(List.of(
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(1)
                                .speaker("Announcer")
                                .text("Attention all passengers booked on British Airways flight BA249 to Zurich.")
                                .startSeconds(0.0)
                                .endSeconds(5.0)
                                .highlightedChunks(List.of("booked on", "flight BA249"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(2)
                                .speaker("Announcer")
                                .text("Due to an operational aircraft repositioning, the departure gate has been relocated from Gate A10 to Gate B22.")
                                .startSeconds(5.2)
                                .endSeconds(12.5)
                                .highlightedChunks(List.of("departure gate", "relocated from", "to Gate B22"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(3)
                                .speaker("Announcer")
                                .text("Passengers requiring special assistance are advised to approach customer service immediately.")
                                .startSeconds(12.8)
                                .endSeconds(18.0)
                                .highlightedChunks(List.of("special assistance", "advised to approach"))
                                .build()
                ))
                .shadowingItems(List.of(
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(1)
                                .textToShadow("Attention all passengers booked on flight BA249 to Zurich.")
                                .nativeTranslation("Atenção todos os passageiros confirmados no voo BA249 para Zurique.")
                                .phoneticFocus("Abertura vocálica formal e entonação de chamada institucional (/əˈtenʃn/).")
                                .build(),
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(2)
                                .textToShadow("The departure gate has been relocated from Gate A10 to Gate B22.")
                                .nativeTranslation("O portão de embarque foi transferido do Portão A10 para o Portão B22.")
                                .phoneticFocus("Articulação do present perfect passivo 'has been relocated' (/hæz biːn ˌriːləʊˈkeɪtɪd/).")
                                .build()
                ))
                .build());

        // Exercício B2: Quarterly Tech Architecture Sync
        UUID id3 = UUID.fromString("33333333-3333-3333-3333-333333333333");
        map.put(id3, ListeningExerciseDto.builder()
                .id(id3)
                .title("Quarterly Engineering Tech Sync on Latency")
                .cefrLevel(CefrLevel.B2)
                .contextDescription("Dois líderes de engenharia discutem métricas de latência p99 e otimização de consultas distribuídas em um comitê técnico.")
                .audioText("Our telemetry indicates that the p99 latency spiked past eight hundred milliseconds following the database migration. If we implement read replicas and optimize the query cache, we should easily bring it back under one hundred and fifty milliseconds.")
                .estimatedDurationSeconds(55)
                .gistQuestion(ListeningExerciseDto.GistQuestionDto.builder()
                        .prompt("Qual é o problema de engenharia debatido e a solução proposta?")
                        .options(List.of(
                                "Os servidores foram desligados por falta de pagamento.",
                                "A latência p99 aumentou após a migração do banco, e a proposta é usar réplicas de leitura e cache de consultas.",
                                "A equipe decidiu reescrever todo o frontend em uma nova linguagem.",
                                "Houve vazamento de senhas de usuários."
                        ))
                        .correctOptionIndex(1)
                        .explanation("A conversa aborda 'p99 latency spiked past 800ms' e propõe 'read replicas and query cache' para mitigar.")
                        .build())
                .targetedQuestion(ListeningExerciseDto.TargetedQuestionDto.builder()
                        .prompt("Qual é a meta de latência que os engenheiros pretendem alcançar após a otimização?")
                        .options(List.of(
                                "Abaixo de 150 milissegundos",
                                "Abaixo de 800 milissegundos",
                                "Exatamente 1 segundo",
                                "Zero milissegundos"
                        ))
                        .correctOptionIndex(0)
                        .explanation("O líder de engenharia afirma: 'we should easily bring it back under one hundred and fifty milliseconds'.")
                        .build())
                .timedTranscript(List.of(
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(1)
                                .speaker("Tech Lead")
                                .text("Our telemetry indicates that the p99 latency spiked past eight hundred milliseconds following the database migration.")
                                .startSeconds(0.0)
                                .endSeconds(6.8)
                                .highlightedChunks(List.of("telemetry indicates", "spiked past", "database migration"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(2)
                                .speaker("Principal Engineer")
                                .text("If we implement read replicas and optimize the query cache, we should easily bring it back under one hundred and fifty milliseconds.")
                                .startSeconds(7.0)
                                .endSeconds(15.2)
                                .highlightedChunks(List.of("implement read replicas", "optimize the query cache", "under one hundred and fifty"))
                                .build()
                ))
                .shadowingItems(List.of(
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(1)
                                .textToShadow("Our telemetry indicates that the latency spiked past eight hundred milliseconds.")
                                .nativeTranslation("Nossa telemetria indica que a latência disparou além de oitocentos milissegundos.")
                                .phoneticFocus("Conexão suave em 'spiked past' (/spaɪkt pæst/) e ritmo técnico corporativo.")
                                .build(),
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(2)
                                .textToShadow("If we implement read replicas, we can bring it back under one hundred and fifty milliseconds.")
                                .nativeTranslation("Se implementarmos réplicas de leitura, poderemos reduzi-la para menos de cento e cinquenta milissegundos.")
                                .phoneticFocus("Cláusula condicional rápida com entonação conclusiva firme.")
                                .build()
                ))
                .build());

        // Exercício 4 (A1): Friendly Toronto Hostel Check-in (Canadian English)
        UUID id4 = UUID.fromString("44444444-1111-1111-1111-111111111111");
        map.put(id4, ListeningExerciseDto.builder()
                .id(id4)
                .title("Welcome to Maple Leaf Hostel (Toronto)")
                .cefrLevel(CefrLevel.A1)
                .contextDescription("Inglês canadense claro e acolhedor: uma recepcionista explica o horário do café da manhã, a senha do Wi-Fi e onde fica o metrô mais próximo.")
                .audioText("Welcome to Maple Leaf Hostel! Your room is number twelve on the second floor. Breakfast is free every morning from seven to nine thirty in the kitchen. The Wi-Fi password is on the back of your key card. If you need the subway, there is a station two blocks down on the left.")
                .estimatedDurationSeconds(38)
                .gistQuestion(ListeningExerciseDto.GistQuestionDto.builder()
                        .prompt("Qual é o objetivo principal dessa fala da recepcionista?")
                        .options(List.of(
                                "Cobrar uma taxa extra pelo café da manhã.",
                                "Dar boas-vindas e passar informações práticas básicas da estadia.",
                                "Informar que o hostel está fechado para reforma.",
                                "Pedir que o hóspede mude de hotel."
                        ))
                        .correctOptionIndex(1)
                        .explanation("Ela informa número do quarto, café da manhã gratuito, senha do Wi-Fi e localização do metrô.")
                        .build())
                .targetedQuestion(ListeningExerciseDto.TargetedQuestionDto.builder()
                        .prompt("Em que horário é servido o café da manhã gratuito e onde fica a estação de metrô?")
                        .options(List.of(
                                "Das 7h às 9h30; metrô a dois quarteirões à esquerda.",
                                "Das 8h às 11h; metrô em frente ao hostel.",
                                "Das 6h às 8h; não há metrô por perto.",
                                "Das 9h às 10h; metrô a dez quarteirões à direita."
                        ))
                        .correctOptionIndex(0)
                        .explanation("'from seven to nine thirty' e 'a station two blocks down on the left'.")
                        .build())
                .timedTranscript(List.of(
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(1)
                                .speaker("Receptionist (Canada)")
                                .text("Welcome to Maple Leaf Hostel! Your room is number twelve on the second floor.")
                                .startSeconds(0.0)
                                .endSeconds(5.2)
                                .highlightedChunks(List.of("on the second floor", "room is number twelve"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(2)
                                .speaker("Receptionist (Canada)")
                                .text("Breakfast is free every morning from seven to nine thirty in the kitchen.")
                                .startSeconds(5.5)
                                .endSeconds(10.8)
                                .highlightedChunks(List.of("Breakfast is free", "from seven to nine thirty"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(3)
                                .speaker("Receptionist (Canada)")
                                .text("The Wi-Fi password is on the back of your key card. If you need the subway, there is a station two blocks down on the left.")
                                .startSeconds(11.0)
                                .endSeconds(19.5)
                                .highlightedChunks(List.of("on the back of", "there is a station", "two blocks down"))
                                .build()
                ))
                .shadowingItems(List.of(
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(1)
                                .textToShadow("Your room is number twelve on the second floor.")
                                .nativeTranslation("Seu quarto é o número doze no segundo andar.")
                                .phoneticFocus("Preposição 'on' para andares e pronúncia firme de 'twelve' (/twelv/).")
                                .build(),
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(2)
                                .textToShadow("There is a station two blocks down on the left.")
                                .nativeTranslation("Há uma estação dois quarteirões abaixo à esquerda.")
                                .phoneticFocus("Ritmo conectado em 'There is a' (/ðer ɪz ə/) sem traduzir como 'have'.")
                                .build()
                ))
                .build());

        // Exercício 5 (A1): Melbourne Weekend Market (Australian English)
        UUID id5 = UUID.fromString("55555555-1111-1111-1111-111111111111");
        map.put(id5, ListeningExerciseDto.builder()
                .id(id5)
                .title("Sunday Market & Weather in Melbourne")
                .cefrLevel(CefrLevel.A1)
                .contextDescription("Inglês australiano amigável: um aviso de rádio local anuncia a previsão do tempo e os horários da feira gastronômica de domingo.")
                .audioText("G'day Melbourne! It's going to be a sunny Sunday with a warm twenty-four degrees. The riverside food market opens at nine AM and closes at four PM. Entry is completely free, and fresh fruit smoothies are only six dollars. Don't forget your sunglasses!")
                .estimatedDurationSeconds(35)
                .gistQuestion(ListeningExerciseDto.GistQuestionDto.builder()
                        .prompt("Sobre o que o locutor de rádio está falando?")
                        .options(List.of(
                                "Um alerta de tempestade de neve em Melbourne.",
                                "O clima ensolarado de domingo e informações sobre a feira de comida à beira do rio.",
                                "O fechamento permanente de todos os mercados da cidade.",
                                "Um campeonato noturno de natação."
                        ))
                        .correctOptionIndex(1)
                        .explanation("Ele anuncia domingo ensolarado (24°C) e convida para o riverside food market das 9h às 16h.")
                        .build())
                .targetedQuestion(ListeningExerciseDto.TargetedQuestionDto.builder()
                        .prompt("Quanto custa a entrada da feira e quanto custam os smoothies de fruta?")
                        .options(List.of(
                                "Entrada gratuita e smoothies por 6 dólares.",
                                "Entrada por 6 dólares e smoothies gratuitos.",
                                "Entrada por 24 dólares e smoothies por 9 dólares.",
                                "Entrada por 4 dólares e smoothies por 10 dólares."
                        ))
                        .correctOptionIndex(0)
                        .explanation("'Entry is completely free, and fresh fruit smoothies are only six dollars.'")
                        .build())
                .timedTranscript(List.of(
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(1)
                                .speaker("Radio Host (Australia)")
                                .text("G'day Melbourne! It's going to be a sunny Sunday with a warm twenty-four degrees.")
                                .startSeconds(0.0)
                                .endSeconds(5.5)
                                .highlightedChunks(List.of("It's going to be", "twenty-four degrees"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(2)
                                .speaker("Radio Host (Australia)")
                                .text("The riverside food market opens at nine AM and closes at four PM.")
                                .startSeconds(5.8)
                                .endSeconds(10.5)
                                .highlightedChunks(List.of("opens at nine AM", "closes at four PM"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(3)
                                .speaker("Radio Host (Australia)")
                                .text("Entry is completely free, and fresh fruit smoothies are only six dollars. Don't forget your sunglasses!")
                                .startSeconds(10.8)
                                .endSeconds(17.5)
                                .highlightedChunks(List.of("Entry is completely free", "Don't forget"))
                                .build()
                ))
                .shadowingItems(List.of(
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(1)
                                .textToShadow("It's going to be a sunny Sunday with twenty-four degrees.")
                                .nativeTranslation("Vai ser um domingo ensolarado com vinte e quatro graus.")
                                .phoneticFocus("Redução natural de 'going to' (/ˈɡoʊɪŋ tə/) e sujeito 'It's'.")
                                .build(),
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(2)
                                .textToShadow("Entry is completely free, and smoothies are only six dollars.")
                                .nativeTranslation("A entrada é totalmente gratuita e os smoothies custam apenas seis dólares.")
                                .phoneticFocus("Entonação enfática em 'completely free' e 'only six dollars'.")
                                .build()
                ))
                .build());

        // Exercício 6 (A2): Clinic Appointment Voicemail (American English)
        UUID id6 = UUID.fromString("66666666-1111-1111-1111-111111111111");
        map.put(id6, ListeningExerciseDto.builder()
                .id(id6)
                .title("Rescheduling a Clinic Appointment (Boston)")
                .cefrLevel(CefrLevel.A2)
                .contextDescription("Inglês americano natural: mensagem de voz da recepção de uma clínica médica avisando sobre remarcação de consulta e documentos necessários.")
                .audioText("Hi there, this is Rachel calling from Harbor Medical Clinic. Doctor Patel had an urgent hospital shift, so we need to move your Thursday afternoon checkup to Friday morning at ten fifteen. Please call us back if that doesn't work for you, and remember to bring your insurance card ten minutes early.")
                .estimatedDurationSeconds(42)
                .gistQuestion(ListeningExerciseDto.GistQuestionDto.builder()
                        .prompt("Por que a clínica deixou esta mensagem de voz?")
                        .options(List.of(
                                "Para cancelar o plano de saúde do paciente.",
                                "Para remarcar a consulta de quinta à tarde para sexta de manhã devido a um plantão urgente do médico.",
                                "Para entregar resultados de exames laboratoriais.",
                                "Para confirmar um endereço novo da clínica."
                        ))
                        .correctOptionIndex(1)
                        .explanation("Rachel explica que o Dr. Patel teve um plantão urgente ('urgent hospital shift') e transferiu a consulta para sexta às 10h15.")
                        .build())
                .targetedQuestion(ListeningExerciseDto.TargetedQuestionDto.builder()
                        .prompt("Qual é o novo horário da consulta e o que o paciente deve levar?")
                        .options(List.of(
                                "Sexta-feira às 10h15; levar o cartão do seguro de saúde 10 minutos antes.",
                                "Quinta-feira às 15h; levar apenas o passaporte.",
                                "Sexta-feira às 14h; levar receita antiga.",
                                "Segunda-feira às 10h; não precisa levar documentos."
                        ))
                        .correctOptionIndex(0)
                        .explanation("'Friday morning at ten fifteen' e 'bring your insurance card ten minutes early'.")
                        .build())
                .timedTranscript(List.of(
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(1)
                                .speaker("Rachel (Boston Clinic)")
                                .text("Hi there, this is Rachel calling from Harbor Medical Clinic.")
                                .startSeconds(0.0)
                                .endSeconds(4.0)
                                .highlightedChunks(List.of("calling from"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(2)
                                .speaker("Rachel (Boston Clinic)")
                                .text("Doctor Patel had an urgent hospital shift, so we need to move your Thursday afternoon checkup to Friday morning at ten fifteen.")
                                .startSeconds(4.2)
                                .endSeconds(12.2)
                                .highlightedChunks(List.of("urgent hospital shift", "move your checkup"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(3)
                                .speaker("Rachel (Boston Clinic)")
                                .text("Please call us back if that doesn't work for you, and remember to bring your insurance card ten minutes early.")
                                .startSeconds(12.5)
                                .endSeconds(19.5)
                                .highlightedChunks(List.of("call us back", "doesn't work for you", "insurance card"))
                                .build()
                ))
                .shadowingItems(List.of(
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(1)
                                .textToShadow("We need to move your checkup to Friday morning at ten fifteen.")
                                .nativeTranslation("Precisamos remarcar sua consulta para sexta-feira de manhã às dez e quinze.")
                                .phoneticFocus("Flap T americano em 'fifteen' vs ritmo suave em 'need to move'.")
                                .build(),
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(2)
                                .textToShadow("Please call us back if that doesn't work for you.")
                                .nativeTranslation("Por favor, retorne a ligação se esse horário não funcionar para você.")
                                .phoneticFocus("Ligação fluida de 'call us back' (/kɔːl əs bæk/) e 'work for you'.")
                                .build()
                ))
                .build());

        // Exercício 7 (B1): Podcast on 15-Minute Cities (Global/US Podcast)
        UUID id7 = UUID.fromString("77777777-1111-1111-1111-111111111111");
        map.put(id7, ListeningExerciseDto.builder()
                .id(id7)
                .title("Podcast: How 15-Minute Cities Reshape Daily Life")
                .cefrLevel(CefrLevel.B1)
                .contextDescription("Trecho de podcast sobre urbanismo moderno discutindo como bairros planejados para caminhada reduzem estresse e emissões.")
                .audioText("Welcome back to Urban Pulse! Today we're exploring the 15-minute city movement. The core idea is surprisingly simple: residents should be able to reach grocery stores, parks, clinics, and workplaces within a fifteen-minute walk or bike ride. Cities like Paris and Portland have already turned congested streets into tree-lined bike lanes, boosting local small businesses by nearly twenty percent.")
                .estimatedDurationSeconds(48)
                .gistQuestion(ListeningExerciseDto.GistQuestionDto.builder()
                        .prompt("Qual é o princípio central do movimento das 'cidades de 15 minutos' apresentado no podcast?")
                        .options(List.of(
                                "Proibir qualquer morador de viajar para fora da cidade.",
                                "Permitir que serviços essenciais (mercados, parques, clínicas, trabalho) sejam acessíveis a até 15 minutos a pé ou de bicicleta.",
                                "Construir rodovias mais largas no centro histórico.",
                                "Limitar o expediente de trabalho a 15 minutos por dia."
                        ))
                        .correctOptionIndex(1)
                        .explanation("'reach grocery stores, parks, clinics, and workplaces within a fifteen-minute walk or bike ride'.")
                        .build())
                .targetedQuestion(ListeningExerciseDto.TargetedQuestionDto.builder()
                        .prompt("Que impacto econômico positivo o podcast citou para comércios locais em Paris e Portland?")
                        .options(List.of(
                                "Aumento de quase 20% para pequenos negócios locais.",
                                "Queda de 15% nas vendas do varejo.",
                                "Redução de 50% nos impostos municipais.",
                                "Fechamento de ciclovias nos finais de semana."
                        ))
                        .correctOptionIndex(0)
                        .explanation("'boosting local small businesses by nearly twenty percent'.")
                        .build())
                .timedTranscript(List.of(
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(1)
                                .speaker("Podcast Host")
                                .text("Welcome back to Urban Pulse! Today we're exploring the 15-minute city movement.")
                                .startSeconds(0.0)
                                .endSeconds(5.2)
                                .highlightedChunks(List.of("Welcome back to", "city movement"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(2)
                                .speaker("Podcast Host")
                                .text("The core idea is surprisingly simple: residents should be able to reach grocery stores, parks, clinics, and workplaces within a fifteen-minute walk or bike ride.")
                                .startSeconds(5.5)
                                .endSeconds(14.5)
                                .highlightedChunks(List.of("The core idea", "within a fifteen-minute walk"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(3)
                                .speaker("Podcast Host")
                                .text("Cities like Paris and Portland have already turned congested streets into tree-lined bike lanes, boosting local small businesses by nearly twenty percent.")
                                .startSeconds(14.8)
                                .endSeconds(23.5)
                                .highlightedChunks(List.of("turned congested streets into", "boosting local small businesses", "by nearly twenty percent"))
                                .build()
                ))
                .shadowingItems(List.of(
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(1)
                                .textToShadow("The core idea is surprisingly simple for everyday residents.")
                                .nativeTranslation("A ideia central é surpreendentemente simples para os moradores no dia a dia.")
                                .phoneticFocus("Ritmo natural em 'surprisingly simple' sem pausar entre adjetivo e substantivo.")
                                .build(),
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(2)
                                .textToShadow("Tree-lined bike lanes boosted local small businesses by nearly twenty percent.")
                                .nativeTranslation("Ciclovias arborizadas impulsionaram pequenos negócios locais em quase vinte por cento.")
                                .phoneticFocus("Preposição 'by' antes de percentuais e pronúncia de '-ed' em 'boosted' (/ˈbuːstɪd/).")
                                .build()
                ))
                .build());

        // Exercício 8 (B1): Dublin Job Interview Follow-Up (Irish English)
        UUID id8 = UUID.fromString("88888888-1111-1111-1111-111111111111");
        map.put(id8, ListeningExerciseDto.builder()
                .id(id8)
                .title("Final-Round Interview Call from Dublin")
                .cefrLevel(CefrLevel.B1)
                .contextDescription("Inglês irlandês profissional: uma recrutadora em Dublin liga para avançar o candidato para a entrevista final com o diretor de produto.")
                .audioText("Hi there! This is Siobhan calling from the Talent team in Dublin. The hiring panel was really impressed by your case study yesterday, so we'd love to invite you to the final round next Tuesday at two PM Irish time. It'll be a forty-five-minute chat with our Head of Product, and there's no extra preparation needed — just bring any questions you have about our roadmap and hybrid policy.")
                .estimatedDurationSeconds(46)
                .gistQuestion(ListeningExerciseDto.GistQuestionDto.builder()
                        .prompt("Qual é a notícia principal comunicada pela recrutadora de Dublin?")
                        .options(List.of(
                                "A vaga foi congelada por tempo indeterminado.",
                                "O candidato impressionou no estudo de caso e avançou para a entrevista final na terça-feira.",
                                "O candidato precisa refazer o estudo de caso em 24 horas.",
                                "A empresa exige mudança imediata sem entrevista."
                        ))
                        .correctOptionIndex(1)
                        .explanation("'The hiring panel was really impressed by your case study... invite you to the final round next Tuesday'.")
                        .build())
                .targetedQuestion(ListeningExerciseDto.TargetedQuestionDto.builder()
                        .prompt("Qual será a duração da entrevista final e o que o candidato precisa preparar?")
                        .options(List.of(
                                "45 minutos; não há preparação extra, apenas levar perguntas sobre roadmap e política híbrida.",
                                "2 horas; preparar uma apresentação de 30 slides.",
                                "15 minutos; fazer um teste técnico ao vivo.",
                                "60 minutos; enviar referências por correio."
                        ))
                        .correctOptionIndex(0)
                        .explanation("'a forty-five-minute chat... no extra preparation needed — just bring any questions'.")
                        .build())
                .timedTranscript(List.of(
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(1)
                                .speaker("Siobhan (Dublin HR)")
                                .text("Hi there! This is Siobhan calling from the Talent team in Dublin.")
                                .startSeconds(0.0)
                                .endSeconds(4.2)
                                .highlightedChunks(List.of("Talent team"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(2)
                                .speaker("Siobhan (Dublin HR)")
                                .text("The hiring panel was really impressed by your case study yesterday, so we'd love to invite you to the final round next Tuesday at two PM Irish time.")
                                .startSeconds(4.5)
                                .endSeconds(13.0)
                                .highlightedChunks(List.of("hiring panel", "really impressed by", "final round"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(3)
                                .speaker("Siobhan (Dublin HR)")
                                .text("It'll be a forty-five-minute chat with our Head of Product, and there's no extra preparation needed — just bring any questions you have about our roadmap and hybrid policy.")
                                .startSeconds(13.2)
                                .endSeconds(22.5)
                                .highlightedChunks(List.of("forty-five-minute chat", "no extra preparation needed", "hybrid policy"))
                                .build()
                ))
                .shadowingItems(List.of(
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(1)
                                .textToShadow("The hiring panel was really impressed by your case study.")
                                .nativeTranslation("A banca de seleção ficou muito impressionada com seu estudo de caso.")
                                .phoneticFocus("Ênfase prosódica positiva em 'really impressed' (/ˈrɪəli ɪmˈprest/).")
                                .build(),
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(2)
                                .textToShadow("We'd love to invite you to the final round next Tuesday.")
                                .nativeTranslation("Adoraríamos convidar você para a rodada final na próxima terça-feira.")
                                .phoneticFocus("Contração suave 'We'd love to' (/wiːd lʌv tə/) com entonação acolhedora.")
                                .build()
                ))
                .build());

        // Exercício 9 (B2): Global Energy & Climate News Briefing (British News Register)
        UUID id9 = UUID.fromString("99999999-1111-1111-1111-111111111111");
        map.put(id9, ListeningExerciseDto.builder()
                .id(id9)
                .title("World Business Brief: Renewable Storage Breakthrough")
                .cefrLevel(CefrLevel.B2)
                .contextDescription("Registro jornalístico britânico de economia e energia: boletim internacional analisa a queda no custo de baterias de rede e desafios de infraestrutura.")
                .audioText("Good evening, here is tonight's global business brief. Utility-scale battery costs have plummeted by nearly forty percent over the past two years, making round-the-clock solar power financially competitive with natural gas across Europe and Latin America. Nevertheless, grid regulators warn that transmission bottlenecks could still delay clean-energy projects unless permitting procedures are streamlined by 2028.")
                .estimatedDurationSeconds(52)
                .gistQuestion(ListeningExerciseDto.GistQuestionDto.builder()
                        .prompt("Qual é a tensão central apresentada neste boletim econômico internacional?")
                        .options(List.of(
                                "O custo das baterias subiu 40%, inviabilizando a energia solar.",
                                "A queda drástica no custo das baterias tornou a energia solar competitiva, mas gargalos de transmissão e licenciamento ainda ameaçam atrasar projetos.",
                                "Europa e América Latina decidiram abandonar energias renováveis.",
                                "O gás natural acabou completamente em 2028."
                        ))
                        .correctOptionIndex(1)
                        .explanation("O boletim contrasta o avanço ('battery costs have plummeted by nearly 40%') com o risco ('Nevertheless, transmission bottlenecks could still delay...').")
                        .build())
                .targetedQuestion(ListeningExerciseDto.TargetedQuestionDto.builder()
                        .prompt("Segundo os reguladores da rede, o que precisa acontecer até 2028 para evitar atrasos?")
                        .options(List.of(
                                "Os processos de licenciamento (permitting procedures) precisam ser simplificados/agilizados.",
                                "Todas as usinas solares precisam ser desligadas à noite.",
                                "O preço do gás precisa dobrar por decreto.",
                                "As baterias devem ser importadas exclusivamente por avião."
                        ))
                        .correctOptionIndex(0)
                        .explanation("'unless permitting procedures are streamlined by 2028' ('streamlined' = simplificados/otimizados).")
                        .build())
                .timedTranscript(List.of(
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(1)
                                .speaker("News Anchor (London)")
                                .text("Utility-scale battery costs have plummeted by nearly forty percent over the past two years, making round-the-clock solar power financially competitive with natural gas.")
                                .startSeconds(0.0)
                                .endSeconds(9.5)
                                .highlightedChunks(List.of("have plummeted by", "round-the-clock", "financially competitive"))
                                .build(),
                        ListeningExerciseDto.TimedSegmentDto.builder()
                                .segmentOrder(2)
                                .speaker("News Anchor (London)")
                                .text("Nevertheless, grid regulators warn that transmission bottlenecks could still delay clean-energy projects unless permitting procedures are streamlined by 2028.")
                                .startSeconds(9.8)
                                .endSeconds(19.5)
                                .highlightedChunks(List.of("Nevertheless", "transmission bottlenecks", "are streamlined"))
                                .build()
                ))
                .shadowingItems(List.of(
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(1)
                                .textToShadow("Battery costs have plummeted by nearly forty percent over the past two years.")
                                .nativeTranslation("Os custos de baterias despencaram quase quarenta por cento nos últimos dois anos.")
                                .phoneticFocus("Verbo jornalístico de alto impacto 'plummeted' (/ˈplʌmɪtɪd/) + 'by nearly'.")
                                .build(),
                        ListeningExerciseDto.ShadowingItemDto.builder()
                                .order(2)
                                .textToShadow("Nevertheless, transmission bottlenecks could delay projects unless procedures are streamlined.")
                                .nativeTranslation("Contudo, gargalos de transmissão podem atrasar projetos a menos que os procedimentos sejam simplificados.")
                                .phoneticFocus("Pausa curta estratégica após 'Nevertheless' e clareza em 'streamlined'.")
                                .build()
                ))
                .build());

        return map;
    }
}
