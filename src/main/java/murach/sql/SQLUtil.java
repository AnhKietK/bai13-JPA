package murach.sql;

import jakarta.persistence.Tuple;
import java.util.List;
import murach.data.DBUtil;

public class SQLUtil {
    public static String execute(String sql) {
        return DBUtil.getEmFactory().callInTransaction(em -> {
            if (sql.regionMatches(true, 0, "select", 0, 6)) {
                var rows = em.createNativeQuery(sql, Tuple.class).getResultList();
                return getHtmlTable(rows);
            }
            int count = em.createNativeQuery(sql).executeUpdate();
            return "<p>The statement executed successfully."
                    + (count == 0 ? "" : "<br>" + count + " row(s) affected.") + "</p>";
        });
    }

    private static String getHtmlTable(List<Tuple> rows) {
        if (rows.isEmpty()) {
            return "<p>0 rows returned.</p>";
        }
        var html = new StringBuilder("<table><tr>");
        for (var column : rows.getFirst().getElements()) {
            html.append("<th>").append(escapeHtml(column.getAlias())).append("</th>");
        }
        html.append("</tr>");
        for (Tuple row : rows) {
            html.append("<tr>");
            for (Object value : row.toArray()) {
                html.append("<td>").append(escapeHtml(value)).append("</td>");
            }
            html.append("</tr>");
        }
        return html.append("</table>").toString();
    }

    private static String escapeHtml(Object value) {
        return value == null ? "" : value.toString().replace("&", "&amp;")
                .replace("<", "&lt;").replace(">", "&gt;");
    }
}
