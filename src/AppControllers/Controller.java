
package AppControllers;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import modelo.Producto;


public class Controller implements Initializable {
    
    @FXML 
    private AnchorPane scenePane;
    
    @FXML 
    private TableView<Producto> tblProductos;
    
    @FXML 
    private TableColumn<Producto, String> colNombre;
    
    @FXML 
    private TableColumn<Producto, Double> colPrecio;
    
    @FXML 
    private TableColumn<Producto, Integer> colStock;
    
    @FXML 
    private ListView<String> lstCarrito;
    
    @FXML 
    private TextField txtCantidad;
    
    @FXML
    private Label lblMensaje;

    private ObservableList<Producto> listaProductos = FXCollections.observableArrayList();
    private ObservableList<String> listaCarrito = FXCollections.observableArrayList();
    
    //No creo que sea necesario pero lo agregue de habito profe
    public void cerrar(){
        Stage stage = (Stage) scenePane.getScene().getWindow();
        stage.close();         
    }
    
    
    private java.util.ArrayList<Producto> productosEnCarrito = new java.util.ArrayList<>();
    private java.util.ArrayList<Integer> cantidadesEnCarrito = new java.util.ArrayList<>();
    
    public void agregarCarrito(){
        
        Producto productos = tblProductos.getSelectionModel().getSelectedItem();
        if (productos == null) {
            lblMensaje.setText("Por favor, seleccione un producto de la tabla.");
            return;
        }try{
            int cant = Integer.parseInt(txtCantidad.getText());
            if (cant <= 0) {
                lblMensaje.setText("La cantidad debe ser mayor a 0.");
                return;
            }
            if (cant > productos.getStock()) {
                lblMensaje.setText("No hay stock suficiente para este producto.");
                return;
            }
            listaCarrito.add(productos.getNombre() + ":   " + cant);

            productosEnCarrito.add(productos);
            cantidadesEnCarrito.add(cant);

            txtCantidad.clear();

        } catch (NumberFormatException e) {
            lblMensaje.setText("Por favor, ingrese un número entero válido.");
        }   
    }
    
    public void comprar(){
        if (productosEnCarrito.isEmpty()) {
            lblMensaje.setText("Carrito vacío. Agregue productos primero.");
            return;
        }
        double totalPagar = 0.0;
        StringBuilder ticket = new StringBuilder();
        ticket.append("Nombre producto\tCantidad\tSubtotal\n");
        ticket.append("--------------------------------------------------\n");

        for (int i = 0; i < productosEnCarrito.size(); i++) {
            Producto productos = productosEnCarrito.get(i);
            int cant = cantidadesEnCarrito.get(i);

            double subtotal = productos.getPrecio() * cant;
            totalPagar += subtotal;

            ticket.append(productos.getNombre()).append("\t");
            ticket.append(cant).append("\t\t$");
            ticket.append(subtotal).append("\n");

            productos.setStock(productos.getStock() - cant); //¿Actualizar Stock?
        }
        ticket.append("\nTOTAL A PAGAR: $").append(totalPagar);

        try (FileWriter fw = new FileWriter("ticket.txt")) {
            fw.write(ticket.toString());
        } catch (IOException e) {
            lblMensaje.setText("Error al generar el ticket de compra.");
            return;
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("productos.dat"))){
            oos.writeObject(new ArrayList<>(listaProductos));
        } catch (IOException e){
            lblMensaje.setText("Error al actualizar la base de datos de productos.");
            return;
        }

        productosEnCarrito.clear();
        cantidadesEnCarrito.clear();
        listaCarrito.clear();
        tblProductos.refresh();

        lblMensaje.setText("¡Compra exitosa! Ticket generado.");
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
    
        tblProductos.setItems(listaProductos);
        lstCarrito.setItems(listaCarrito);

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("productos.dat"))) {
            List<Producto> productosLeidos = (List<Producto>) ois.readObject();
            listaProductos.addAll(productosLeidos);
        } catch (Exception e) {
        lblMensaje.setText("Error al leer el archivo: " + e.getMessage());
        }
    }    
    
}
