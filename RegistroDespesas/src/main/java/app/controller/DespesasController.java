package app.controller;

import java.util.List;
import app.dao.DespesaDAO;
import app.model.Despesa;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.ResourceBundle;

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
                    setText(String.format("R$ %.2f", valor));
                }
            }
        });

        // Preenche o ComboBox e o DatePicker
        cbCategoria.setItems(FXCollections.observableArrayList(CATEGORIAS));
        dpData.setValue(LocalDate.now());

        // Carrega os dados iniciais
        carregarDespesas();

        // Listener para seleção de linha na TableView
        tvDespesas.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                despesaSelecionada = newSelection;
                preencherFormulario(newSelection);

                btnAdicionar.setDisable(true);
                btnAtualizar.setDisable(false);
                btnExcluir.setDisable(false);
            } else {
                despesaSelecionada = null;
                limparFormulario();

                btnAdicionar.setDisable(false);
                btnAtualizar.setDisable(true);
                btnExcluir.setDisable(true);
            }
        });
    }

    private void carregarDespesas() {
        try {
            listaDespesas.setAll(despesaDAO.listarDespesas());
            tvDespesas.setItems(listaDespesas);
            atualizarTotalDespesas();
        } catch (IOException e) {
            exibirAlerta(AlertType.ERROR, "Erro de Leitura", "Não foi possível carregar as despesas do arquivo CSV.", e.getMessage());
        }
    }

    private void atualizarTotalDespesas() {
        try {
            double total = despesaDAO.calcularTotalDespesas();
            lblTotalDespesas.setText(String.format("R$ %.2f", total));
        } catch (IOException e) {
            lblTotalDespesas.setText("ERRO");
            System.err.println("Erro ao calcular total: " + e.getMessage());
        }
    }

    private void preencherFormulario(Despesa d) {
        txtDescricao.setText(d.getDescricao());
        txtValor.setText(String.format("%.2f", d.getValor()));
        dpData.setValue(d.getData());
        cbCategoria.setValue(d.getCategoria());
    }

    private void limparFormulario() {
        txtDescricao.clear();
        txtValor.clear();
        dpData.setValue(LocalDate.now());
        cbCategoria.getSelectionModel().clearSelection();
        tvDespesas.getSelectionModel().clearSelection();
    }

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
            Despesa novaDespesa = getDespesaDoFormulario(0);

            despesaDAO.salvarDespesa(novaDespesa);
            listaDespesas.add(novaDespesa);

            limparFormulario();
            atualizarTotalDespesas();
            exibirAlerta(AlertType.INFORMATION, "Sucesso", "Despesa adicionada com sucesso.", null);

        } catch (IllegalArgumentException e) {
            exibirAlerta(AlertType.WARNING, "Erro de Validação", "Corrija os dados:", e.getMessage());
        } catch (IOException e) {
            exibirAlerta(AlertType.ERROR, "Erro de Persistência", "Falha ao salvar a despesa.", e.getMessage());
        }
    }

    @FXML
    private void handleAtualizarDespesa() {
        if (despesaSelecionada == null) return;

        try {
            Despesa despesaAtualizada = getDespesaDoFormulario(despesaSelecionada.getId());

            despesaDAO.atualizarDespesa(despesaAtualizada);

            // Atualiza a lista observável
            listaDespesas.removeIf(d -> d.getId() == despesaAtualizada.getId());
            listaDespesas.add(despesaAtualizada);
            tvDespesas.refresh();

            limparFormulario();
            tvDespesas.getSelectionModel().clearSelection();
            atualizarTotalDespesas();
            exibirAlerta(AlertType.INFORMATION, "Sucesso", "Despesa atualizada com sucesso.", null);

        } catch (IllegalArgumentException e) {
            exibirAlerta(AlertType.WARNING, "Erro de Validação", "Corrija os dados:", e.getMessage());
        } catch (IOException e) {
            exibirAlerta(AlertType.ERROR, "Erro de Persistência", "Falha ao atualizar a despesa:", e.getMessage());
        }
    }

    @FXML
    private void handleExcluirDespesa() {
        if (despesaSelecionada == null) {
            exibirAlerta(AlertType.WARNING, "Nenhuma Seleção", "Selecione uma despesa para excluir.", null);
            return;
        }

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

            } catch (IOException e) {
                exibirAlerta(AlertType.ERROR, "Erro de Persistência", "Falha ao excluir a despesa:", e.getMessage());
            }
        }
    }

    private void exibirAlerta(AlertType type, String titulo, String cabecalho, String conteudo) {
        Alert alert = new Alert(type);
        alert.setTitle(titulo);
        alert.setHeaderText(cabecalho);
        alert.setContentText(conteudo);
        alert.showAndWait();
    }
}