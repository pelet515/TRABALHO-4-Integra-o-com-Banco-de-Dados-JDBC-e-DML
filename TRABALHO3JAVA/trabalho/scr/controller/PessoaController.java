package controller;

import dao.PessoaDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import model.Pessoa;
import view.CadastroView;

/**
 * Controller da tela de cadastro. Fluxo completo: View -> Controller -> DAO -> BD.
 * Nenhum dado fica apenas em memória: toda operação passa pelo PessoaDAO (JDBC).
 */
public class PessoaController {

    private final CadastroView view;
    private final PessoaDAO pessoaDAO;
    // ObservableList é necessária para que a TableView atualize visualmente em tempo real
    private final ObservableList<Pessoa> listaPessoas;

    public PessoaController(CadastroView view) {
        this.view = view;
        this.pessoaDAO = new PessoaDAO();
        this.listaPessoas = FXCollections.observableArrayList();

        // Vincula a lista interna à tabela da View
        this.view.getTabela().setItems(listaPessoas);

        // Inicializa os ouvintes de eventos (ActionHandlers)
        inicializarEventos();

        // Já carrega os registros persistidos no banco ao abrir a tela
        try {
            atualizarTabela();
        } catch (RuntimeException ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private void inicializarEventos() {
        // Evento Salvar -> INSERT no banco via DAO
        view.getBtnSalvar().setOnAction(e -> {
            try {
                Pessoa novaPessoa = new Pessoa(
                        view.getTxtNome().getText(),
                        view.getTxtCpf().getText(),
                        view.getTxtEmail().getText(),
                        view.getTxtTelefone().getText()
                );
                pessoaDAO.salvar(novaPessoa);
                atualizarTabela();
                limparCampos();
                mostrarInfo("Pessoa salva no banco de dados com sucesso!");
            } catch (RuntimeException ex) {
                mostrarErro(ex.getMessage());
            }
        });

        // Evento Cancelar -> apenas limpa os campos
        view.getBtnCancelar().setOnAction(e -> {
            limparCampos();
            view.getTabela().getSelectionModel().clearSelection();
            System.out.println("Operação cancelada. Campos limpos.");
        });

        // Evento Listar -> SELECT no banco via DAO e atualiza a TableView
        view.getBtnListar().setOnAction(e -> {
            try {
                atualizarTabela();
                System.out.println("--- Lista de Pessoas (banco de dados) ---");
                for (Pessoa p : listaPessoas) {
                    System.out.println(p.toString());
                }
                System.out.println("-----------------------------------------");
            } catch (RuntimeException ex) {
                mostrarErro(ex.getMessage());
            }
        });

        // Evento Editar -> UPDATE no banco (registro selecionado na tabela)
        view.getBtnEditar().setOnAction(e -> {
            Pessoa selecionada = view.getTabela().getSelectionModel().getSelectedItem();
            if (selecionada == null) {
                mostrarErro("Selecione uma pessoa na tabela para editar.");
                return;
            }
            try {
                selecionada.setNome(view.getTxtNome().getText());
                selecionada.setCpf(view.getTxtCpf().getText());
                selecionada.setEmail(view.getTxtEmail().getText());
                selecionada.setTelefone(view.getTxtTelefone().getText());
                pessoaDAO.editar(selecionada);
                atualizarTabela();
                limparCampos();
                mostrarInfo("Pessoa atualizada com sucesso!");
            } catch (RuntimeException ex) {
                mostrarErro(ex.getMessage());
            }
        });

        // Evento Excluir -> DELETE no banco (registro selecionado na tabela)
        view.getBtnExcluir().setOnAction(e -> {
            Pessoa selecionada = view.getTabela().getSelectionModel().getSelectedItem();
            if (selecionada == null) {
                mostrarErro("Selecione uma pessoa na tabela para excluir.");
                return;
            }
            try {
                pessoaDAO.excluir(selecionada);
                atualizarTabela();
                limparCampos();
                mostrarInfo("Pessoa excluída com sucesso!");
            } catch (RuntimeException ex) {
                mostrarErro(ex.getMessage());
            }
        });

        // Ao clicar numa linha da tabela, preenche os campos (facilita Editar/Excluir)
        view.getTabela().getSelectionModel().selectedItemProperty().addListener((obs, antiga, nova) -> {
            if (nova != null) {
                view.getTxtNome().setText(nova.getNome());
                view.getTxtCpf().setText(nova.getCpf());
                view.getTxtEmail().setText(nova.getEmail());
                view.getTxtTelefone().setText(nova.getTelefone());
            }
        });
    }

    // Recarrega a TableView a partir do banco (SELECT * FROM pessoa)
    private void atualizarTabela() {
        listaPessoas.setAll(pessoaDAO.listar());
    }

    private void limparCampos() {
        view.getTxtNome().clear();
        view.getTxtCpf().clear();
        view.getTxtEmail().clear();
        view.getTxtTelefone().clear();
    }

    private void mostrarInfo(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, mensagem);
        alert.setTitle("Sucesso");
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void mostrarErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR, mensagem);
        alert.setTitle("Erro");
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
