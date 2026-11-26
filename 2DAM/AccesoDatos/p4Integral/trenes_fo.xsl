<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:fo="http://www.w3.org/1999/XSL/Format">

    <xsl:output method="xml" encoding="UTF-8" indent="yes"/>

    <xsl:template match="/fabricantes">
        <fo:root font-family="Helvetica" font-size="9pt">
            <fo:layout-master-set>
                <fo:simple-page-master master-name="pagina"
                                       page-width="21cm" page-height="29.7cm"
                                       margin="1.5cm">
                    <fo:region-body/>
                </fo:simple-page-master>
            </fo:layout-master-set>

            <fo:page-sequence master-reference="pagina">
                <fo:flow flow-name="xsl-region-body">
                    <fo:block font-size="18pt" font-weight="bold" space-after="12pt">
                        Catálogo de trenes por fabricante
                    </fo:block>
                    <xsl:apply-templates select="fabricante"/>
                </fo:flow>
            </fo:page-sequence>
        </fo:root>
    </xsl:template>

    <xsl:template match="fabricante">
        <fo:block font-size="13pt" font-weight="bold" space-before="14pt" keep-with-next="always">
            <xsl:value-of select="nombre"/> (<xsl:value-of select="pais"/>)
        </fo:block>
        <fo:block space-after="6pt" keep-with-next="always">
            Sede: <xsl:value-of select="ciudad"/> |
            Fundada en <xsl:value-of select="anioFundacion"/> |
            <xsl:value-of select="especialidad"/>
        </fo:block>

        <fo:table table-layout="fixed" width="100%" border="0.5pt solid black">
            <fo:table-column column-width="proportional-column-width(1)"/>
            <fo:table-column column-width="proportional-column-width(3)"/>
            <fo:table-column column-width="proportional-column-width(2)"/>
            <fo:table-column column-width="proportional-column-width(2)"/>
            <fo:table-column column-width="proportional-column-width(3)"/>
            <fo:table-column column-width="proportional-column-width(2)"/>

            <fo:table-header>
                <fo:table-row background-color="#2c5282" color="white" font-weight="bold">
                    <fo:table-cell padding="3pt"><fo:block>ID</fo:block></fo:table-cell>
                    <fo:table-cell padding="3pt"><fo:block>Modelo</fo:block></fo:table-cell>
                    <fo:table-cell padding="3pt"><fo:block>Vagones</fo:block></fo:table-cell>
                    <fo:table-cell padding="3pt"><fo:block>Capacidad</fo:block></fo:table-cell>
                    <fo:table-cell padding="3pt"><fo:block>Vel. máx. (km/h)</fo:block></fo:table-cell>
                    <fo:table-cell padding="3pt"><fo:block>Combustible</fo:block></fo:table-cell>
                </fo:table-row>
            </fo:table-header>

            <fo:table-body>
                <xsl:for-each select="trenes/tren">
                    <fo:table-row border-bottom="0.3pt solid #999999">
                        <fo:table-cell padding="3pt"><fo:block><xsl:value-of select="id"/></fo:block></fo:table-cell>
                        <fo:table-cell padding="3pt"><fo:block><xsl:value-of select="modelo"/></fo:block></fo:table-cell>
                        <fo:table-cell padding="3pt"><fo:block><xsl:value-of select="numeroVagones"/></fo:block></fo:table-cell>
                        <fo:table-cell padding="3pt"><fo:block><xsl:value-of select="capacidadPasajeros"/></fo:block></fo:table-cell>
                        <fo:table-cell padding="3pt"><fo:block><xsl:value-of select="velocidadMaxima"/></fo:block></fo:table-cell>
                        <fo:table-cell padding="3pt"><fo:block><xsl:value-of select="tipoCombustible"/></fo:block></fo:table-cell>
                    </fo:table-row>
                </xsl:for-each>
            </fo:table-body>
        </fo:table>
    </xsl:template>

</xsl:stylesheet>