package org.vaadin.demo.views.nutshell.helloworld;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import org.vaadin.demo.views.shared.sourcecode.HasSourceCode;

@PageTitle("Hello World")
@Route("vaadin-in-a-nutshell/hello-world")
// Also the start page of the app.
@RouteAlias("")
@Menu(order = 1)
public class HelloWorldView extends HorizontalLayout implements HasSourceCode {

    private TextField name;
    private Button sayHello;

    public HelloWorldView() {
        name = new TextField("Your name");
        sayHello = new Button("Say hello");
        sayHello.addClickListener(e -> {
            Notification.show("Hello " + name.getValue());
        });
        sayHello.addClickShortcut(Key.ENTER);

        setVerticalComponentAlignment(Alignment.BASELINE, name, sayHello);
        setPadding(true);

        add(name, sayHello);
    }
}
