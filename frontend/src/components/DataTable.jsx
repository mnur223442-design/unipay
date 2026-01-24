import React from "react";
import { formatBoolean } from "../utils/format";

export default function DataTable({ columns = [], rows = [] }) {
  return (
    <div className="table-wrap">
      <table className="table">
        <thead>
          <tr>
            {columns.map((col) => (
              <th key={col.key}>{col.label}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((row, index) => (
            <tr key={row.id || index}>
              {columns.map((col) => {
                const value = row[col.key];
                if (col.render) {
                  return <td key={col.key}>{col.render(value, row, index)}</td>;
                }
                if (typeof value === "boolean") {
                  return <td key={col.key}>{formatBoolean(value)}</td>;
                }
                return <td key={col.key}>{value ?? "-"}</td>;
              })}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
