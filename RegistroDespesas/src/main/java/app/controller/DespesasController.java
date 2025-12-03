package app.controller;

import java.util.List; // ESSENCIAL!

import app.dao.DespesaDAO;
import app.dao.JPAUtil; // Adicionar o utilitário JPA para fechar a fábrica no encerramento
import app.model.Despesa;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.ResourceBundle;
import java.util.Optional; // Adicionar Optional para o buscarDespesaPorId (embora não usado aqui)

// Remover: import java.io.IOException; // Não é mais usado pelo DAO JPA!

public class DespesasController implements Initializable {

    // Componentes FXML
    @FXML private TextField txtDescricao;
    @FXML private TextField txtValor;
    @FXML private DatePicker dpData;
    @FXML private ComboBox<String> cbCategoria;
    @FXML private TableView<Despesa> tvDespesas;
    @FXML private TableColumn<Despesa, Integer> colId;
    @FXML private TableColumn<Despesa, String> colDescricao;
    @FXML private TableColumn<Despesa, Double> colValor;
    @FXML private TableColumn<Despesa, LocalDate> colData;
    @FXML private TableColumn<Despesa, String> colCategoria;
    @FXML private Label lblTotalDespesas;
    @FXML private Button btnAdicionar;
    @FXML private Button btnAtualizar;
    @FXML private Button btnExcluir;

    private DespesaDAO despesaDAO;
    private ObservableList<Despesa> listaDespesas;
    private Despesa despesaSelecionada = null;

    // Categorias predefinidas
    private final List<String> CATEGORIAS = Arrays.asList(
            "Alimentação", "Transporte", "Lazer", "Moradia", "Saúde", "Educação", "Outros"
    );

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        despesaDAO = new DespesaDAO();
        listaDespesas = FXCollections.observableArrayList();

        // Configura as colunas da TableView
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colValor.setCellValueFactory(new PropertyValueFactory<>("valor"));
        colData.setCellValueFactory(new PropertyValueFactory<>("data"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));

        // Formatação de Valor (para exibir R$)
        colValor.setCellFactory(tc -> new TableCell<Despesa, Double>() {
            @Override
            protected void updateItem(Double valor, boolean empty) {
                super.updateItem(valor, empty);
                if (empty || valor == null) {
                    setText(null);
                } else {
                    // Formata para R$ X.XX
                    setText(String.format("R$ %.2f", valor));
                }
            }
        });

        // Preenche o ComboBox e o DatePicker
        cbCategoria.setItems(FXCollections.observableArrayList(CATEGORIAS));
        dpData.setValue(LocalDate.now()); // Data de hoje por padrão

        // Carrega os dados iniciais
        carregarDespesas();

        // Listener para seleção de linha na TableView
        tvDespesas.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                despesaSelecionada = newSelection;
                preencherFormulario(newSelection);

                // Habilita botões de Atualizar e Excluir e desabilita Adicionar
                btnAdicionar.setDisable(true);
                btnAtualizar.setDisable(false);
                btnExcluir.setDisable(false);
            } else {
                despesaSelecionada = null;
                limparFormulario();

                // Habilita Adicionar e desabilita Atualizar e Excluir
                btnAdicionar.setDisable(false);
                btnAtualizar.setDisable(true);
                btnExcluir.setDisable(true);
            }
        });

        // Garante que a fábrica de entidades seja fechada ao final
        // (Isso deve ser idealmente feito no método stop() da classe App, mas é um bom lugar de fallback)
        Runtime.getRuntime().addShutdownHook(new Thread(JPAUtil::closeEntityManagerFactory));

    }

    /**
     * Carrega as despesas do DAO e atualiza a TableView e o Total.
     * Trata Exception, pois o DAO JPA lança RuntimeExceptions.
     */
    private void carregarDespesas() {
        try {
            listaDespesas.setAll(despesaDAO.listarDespesas());
            tvDespesas.setItems(listaDespesas);
            atualizarTotalDespesas();
        } catch (Exception e) {
            // Captura erros de banco de dados/JPA
            exibirAlerta(AlertType.ERROR, "Erro de Persistência", "Não foi possível carregar as despesas do banco de dados.", e.getMessage());
        }
    }

    /**
     * Calcula e exibe o total das despesas.
     * Nota: O método calcularTotalDespesas() deve ser implementado no DAO JPA.
     */
    private void atualizarTotalDespesas() {
        // Se o DAO JPA não tiver um método calcularTotalDespesas(),
        // usamos a lista carregada na memória (menos ideal para grandes volumes, mas funciona).
        double total = listaDespesas.stream()
                .mapToDouble(Despesa::getValor)
                .sum();

        lblTotalDespesas.setText(String.format("R$ %.2f", total));
    }

    /**
     * Preenche os campos do formulário com a despesa selecionada.
     */
    private void preencherFormulario(Despesa d) {
        txtDescricao.setText(d.getDescricao());
        // Ajuste: O valor pode ser um problema de localização, mas String.format("%.2f", d.getValor()) é seguro.
        txtValor.setText(String.format("%.2f", d.getValor()).replace(",", "."));
        dpData.setValue(d.getData());
        cbCategoria.setValue(d.getCategoria());
    }

    /**
     * Limpa todos os campos do formulário.
     */
    private void limparFormulario() {
        txtDescricao.clear();
        txtValor.clear();
        dpData.setValue(LocalDate.now());
        cbCategoria.getSelectionModel().clearSelection();
        tvDespesas.getSelectionModel().clearSelection();
    }

    /**
     * Valida e extrai os dados do formulário para criar um objeto Despesa.
     */
    private Despesa getDespesaDoFormulario(int id) throws IllegalArgumentException {
        String descricao = txtDescricao.getText();
        String valorStr = txtValor.getText().replace(",", ".");
        LocalDate data = dpData.getValue();
        String categoria = cbCategoria.getValue();

        if (descricao.isEmpty() || valorStr.isEmpty() || data == null || categoria == null) {
            throw new IllegalArgumentException("Todos os campos devem ser preenchidos.");
        }

        double valor;
        try {
            valor = Double.parseDouble(valorStr);
            if (valor <= 0) {
                throw new IllegalArgumentException("O valor deve ser um número positivo.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor inválido. Use apenas números.");
        }

        return new Despesa(id, descricao, valor, data, categoria);
    }

// --- Handlers de Ação dos Botões ---

    @FXML
    private void handleAdicionarDespesa() {
        try {
            // O ID é 0, o JPA/Hibernate irá ignorá-lo e o PostgreSQL irá gerar o ID real.
            Despesa novaDespesa = getDespesaDoFormulario(0);

            despesaDAO.salvarDespesa(novaDespesa);

            // O JPA/Hibernate atualiza o objeto novaDespesa com o ID gerado (Autogeração)
            listaDespesas.add(novaDespesa);

            limparFormulario();
            atualizarTotalDespesas();
            exibirAlerta(AlertType.INFORMATION, "Sucesso", "Despesa adicionada com sucesso.", null);

        } catch (IllegalArgumentException e) {
            exibirAlerta(AlertType.WARNING, "Erro de Validação", "Corrija os dados:", e.getMessage());
        } catch (Exception e) { // Captura RuntimeException do DAO JPA
            exibirAlerta(AlertType.ERROR, "Erro de Persistência", "Falha ao salvar a despesa no banco de dados.", e.getMessage());
        }
    }

    @FXML
    private void handleAtualizarDespesa() {
        if (despesaSelecionada == null) return;

        try {
            // Obtém os novos dados, mantendo o ID da despesa selecionada
            Despesa despesaAtualizada = getDespesaDoFormulario(despesaSelecionada.getId());

            despesaDAO.atualizarDespesa(despesaAtualizada);

            // Atualiza a lista observável
            listaDespesas.removeIf(d -> d.getId() == despesaAtualizada.getId());
            listaDespesas.add(despesaAtualizada);

            limparFormulario();
            tvDespesas.getSelectionModel().clearSelection();
            atualizarTotalDespesas();
            exibirAlerta(AlertType.INFORMATION, "Sucesso", "Despesa atualizada com sucesso.", null);

        } catch (IllegalArgumentException e) {
            exibirAlerta(AlertType.WARNING, "Erro de Validação", "Corrija os dados:", e.getMessage());
        } catch (Exception e) { // Captura RuntimeException do DAO JPA
            exibirAlerta(AlertType.ERROR, "Erro de Persistência", "Falha ao atualizar a despesa no banco de dados.", e.getMessage());
        }
    }

    @FXML
    private void handleExcluirDespesa() {
        if (despesaSelecionada == null) {
            exibirAlerta(AlertType.WARNING, "Nenhuma Seleção", "Selecione uma despesa para excluir.", null);
            return;
        }

        // Confirmação de exclusão
        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Confirmação");
        confirm.setHeaderText("Excluir Despesa");
        confirm.setContentText("Tem certeza que deseja excluir a despesa: " + despesaSelecionada.getDescricao() + "?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            try {
                despesaDAO.excluirDespesa(despesaSelecionada.getId());
                listaDespesas.remove(despesaSelecionada);

                limparFormulario();
                tvDespesas.getSelectionModel().clearSelection();
                atualizarTotalDespesas();
                exibirAlerta(AlertType.INFORMATION, "Sucesso", "Despesa excluída com sucesso.", null);

            } catch (Exception e) { // Captura RuntimeException do DAO JPA
                exibirAlerta(AlertType.ERROR, "Erro de Persistência", "Falha ao excluir a despesa do banco de dados.", e.getMessage());
            }
        }
    }

    /**
     * Método utilitário para exibir Alertas.
     */
    private void exibirAlerta(AlertType type, String titulo, String cabecalho, String conteudo) {
        Alert alert = new Alert(type);
        alert.setTitle(titulo);
        alert.setHeaderText(cabecalho);
        alert.setContentText(conteudo);
        alert.showAndWait();
    }
}