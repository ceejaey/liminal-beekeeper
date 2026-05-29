package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.model;

import java.util.Date;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import net.atlassian.jira.api.model.User;
import net.atlassian.jira.api.model.adf.AdfTextExtractor;
import net.atlassian.jira.api.model.adf.AtlassianDocument;
import net.atlassian.jira.api.model.worklog.Worklog;

public class WorklogTableModel extends GenericModel<Worklog> {

	private static final long serialVersionUID = 1L;

	public WorklogTableModel() {
		super(FXCollections.emptyObservableList());
	}

	public WorklogTableModel(ObservableList<Worklog> worklogs) {
		super(worklogs);
	}

	@Override
	protected void defineColumns() {
		addColumn("Started", Date.class, Worklog::getStarted);
		addColumn("Author", User.class, Worklog::getAuthor);
		addColumn("Time spent", String.class, Worklog::getTimeSpent);
		addColumn("Comment", String.class, w -> formatComment(w.getComment()));
	}

	private static String formatComment(AtlassianDocument comment) {
		if (comment == null) {
			return "";
		}
		return AdfTextExtractor.toPlainText(comment);
	}
}
