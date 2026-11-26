<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

    <xsl:output method="html" encoding="UTF-8" indent="yes"/>

    <xsl:template match="/fabricantes">
        <html>
            <head>
                <title>Trenes por fabricante</title>
                <style>
                    body { font-family: Arial, sans-serif; margin: 30px; }
                    h1 { color: #1f3a5f; }
                    h2 { margin-top: 35px; color: #2c5282; }
                    table { border-collapse: collapse; width: 100%; margin-top: 10px; }
                    th { background: #2c5282; color: white; padding: 8px; text-align: left; }
                    td { border-bottom: 1px solid #ccc; padding: 6px 8px; }
                    tr:nth-child(even) { background: #f2f6fa; }
                    .rapido { font-weight: bold; color: #c53030; }
                    .total td { font-weight: bold; background: #e2e8f0; }
                </style>
            </head>
            <body>
                <h1>Catálogo de trenes por fabricante</h1>
                <xsl:apply-templates select="fabricante"/>
            </body>
        </html>
    </xsl:template>

    <xsl:template match="fabricante">
        <h2><xsl:value-of select="nombre"/> (<xsl:value-of select="pais"/>)</h2>
        <p>
            Sede: <xsl:value-of select="ciudad"/> |
            Fundada en <xsl:value-of select="anioFundacion"/> |
            Especialidad: <xsl:value-of select="especialidad"/>
        </p>
        <table>
            <tr>
                <th>ID</th>
                <th>Modelo</th>
                <th>Vagones</th>
                <th>Capacidad</th>
                <th>Velocidad máx. (km/h)</th>
                <th>Combustible</th>
            </tr>
            <xsl:for-each select="trenes/tren">
                <xsl:sort select="velocidadMaxima" data-type="number" order="descending"/>
                <tr>
                    <td><xsl:value-of select="id"/></td>
                    <td><xsl:value-of select="modelo"/></td>
                    <td><xsl:value-of select="numeroVagones"/></td>
                    <td><xsl:value-of select="capacidadPasajeros"/></td>
                    <td>
                        <xsl:if test="velocidadMaxima &gt; 300">
                            <xsl:attribute name="class">rapido</xsl:attribute>
                        </xsl:if>
                        <xsl:value-of select="velocidadMaxima"/>
                    </td>
                    <td><xsl:value-of select="tipoCombustible"/></td>
                </tr>
            </xsl:for-each>
            <tr class="total">
                <td colspan="3">Total: <xsl:value-of select="count(trenes/tren)"/> trenes</td>
                <td colspan="3"><xsl:value-of select="sum(trenes/tren/capacidadPasajeros)"/> pasajeros</td>
            </tr>
        </table>
    </xsl:template>

</xsl:stylesheet>