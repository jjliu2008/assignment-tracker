"""Export the committed Markdown matrix to PDF (requires reportlab)."""

from pathlib import Path
from xml.sax.saxutils import escape

from reportlab.lib import colors
from reportlab.lib.pagesizes import landscape, letter
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle


def export():
    root = Path(__file__).resolve().parent
    source = (root / 'docs/eisenhower-matrix.md').read_text(encoding='utf-8')
    styles = getSampleStyleSheet()
    cell_style = ParagraphStyle('Cell', parent=styles['BodyText'], fontSize=10, leading=14)

    def paragraph(text, style=cell_style):
        text = escape(text).replace('&lt;br&gt;', '<br/>')
        parts = text.split('**')
        text = ''.join(('<b>' if i % 2 else '</b>') + part if i else part
                       for i, part in enumerate(parts))
        return Paragraph(text, style)

    lines = source.splitlines()
    table_lines = [line for line in lines if line.startswith('|')]
    rows = [[paragraph(cell.strip()) for cell in line.strip('|').split('|')]
            for index, line in enumerate(table_lines) if index != 1]
    table = Table(rows, colWidths=[83, 318.5, 318.5])
    table.setStyle(TableStyle([
        ('VALIGN', (0, 0), (-1, -1), 'TOP'),
        ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor('#e2e8f0')),
        ('BACKGROUND', (0, 1), (0, -1), colors.HexColor('#f1f5f9')),
        ('BACKGROUND', (1, 1), (1, 1), colors.HexColor('#ecfdf5')),
        ('GRID', (0, 0), (-1, -1), 0.6, colors.HexColor('#94a3b8')),
        ('LEFTPADDING', (0, 0), (-1, -1), 10),
        ('RIGHTPADDING', (0, 0), (-1, -1), 10),
        ('TOPPADDING', (0, 0), (-1, -1), 10),
        ('BOTTOMPADDING', (0, 0), (-1, -1), 10),
    ]))
    story = [Paragraph('2.1: The Eisenhower Matrix and Your MVP', styles['Title'])]
    for line in lines[2:]:
        if line.startswith('|'):
            break
        if line.strip():
            story.extend([paragraph(line), Spacer(1, 6)])
    story.extend([Spacer(1, 5), table])
    output = root / 'docs/eisenhower-matrix.pdf'
    doc = SimpleDocTemplate(str(output), pagesize=landscape(letter),
                            rightMargin=36, leftMargin=36, topMargin=28,
                            bottomMargin=28, title='Assignment Tracker - Eisenhower Matrix')
    doc.build(story)
    print(f'Exported {output}')


if __name__ == '__main__':
    export()
