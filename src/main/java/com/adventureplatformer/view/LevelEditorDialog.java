package com.adventureplatformer.view;

import com.adventureplatformer.custom.*;
import com.adventureplatformer.custom.CustomLevel.*;
import com.adventureplatformer.model.World;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Modal editor. The immutable playtest snapshot is independent of the retained draft. */
public final class LevelEditorDialog {
    private CustomLevel draft=CustomLevel.example();
    private CustomLevel result;
    private final ArrayList<Item> objects=new ArrayList<>();
    private final JTextField name=new JTextField(18);
    private final JComboBox<World> theme=new JComboBox<>(World.values());
    private final JComboBox<Kind> palette=new JComboBox<>(Kind.values());
    private final JSpinner width=new JSpinner(new SpinnerNumberModel(90,20,160,5));
    private final JLabel status=new JLabel("Left click: place | right click: erase | Select/drag: edit");
    private final JToggleButton select=new JToggleButton("Select / drag");
    private final JCheckBox snap=new JCheckBox("Snap 5 px",true);
    private final Canvas canvas=new Canvas();
    private int selected=-1,offsetX,offsetY;
    private boolean dragging;
    private JDialog dialog;
    private JScrollPane scroll;
    public CustomLevel show(JFrame owner){
        result=null;loadDraft(draft);dialog=new JDialog(owner,"Build your adventure",true);
        dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter(){@Override public void windowClosing(WindowEvent e){close(false);}});
        JPanel root=new JPanel(new BorderLayout(8,8));root.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        JPanel header=new JPanel(new FlowLayout(FlowLayout.LEFT));header.add(new JLabel("Name"));header.add(name);header.add(new JLabel("Theme"));header.add(theme);
        JPanel toolbar=new JPanel(new FlowLayout(FlowLayout.LEFT));button(toolbar,"New",()->{if(JOptionPane.showConfirmDialog(dialog,"Replace current draft with a blank level?","New level",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)loadDraft(new CustomLevel("Untitled",World.CLASSIC,List.of()));});
        button(toolbar,"Example",()->{if(JOptionPane.showConfirmDialog(dialog,"Replace current draft with the example?","Example",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)loadDraft(CustomLevel.example());});
        button(toolbar,"Load JSON",this::load);button(toolbar,"Save JSON",this::save);button(toolbar,"Check route",()->validateDraft(true));button(toolbar,"Jump in!",()->{if(validateDraft(false)){result=current();close(true);}});
        JPanel north=new JPanel(new BorderLayout());north.add(header,BorderLayout.NORTH);north.add(toolbar,BorderLayout.SOUTH);root.add(north,BorderLayout.NORTH);
        scroll=new JScrollPane(canvas);scroll.setPreferredSize(new Dimension(510,560));root.add(scroll,BorderLayout.CENTER);
        JPanel tools=new JPanel();tools.setLayout(new BoxLayout(tools,BoxLayout.Y_AXIS));tools.setBorder(BorderFactory.createEmptyBorder(8,4,8,4));JLabel paletteTitle=new JLabel("Building kit");paletteTitle.setFont(UiTheme.display(18));tools.add(paletteTitle);palette.setMaximumSize(new Dimension(180,32));tools.add(palette);tools.add(Box.createVerticalStrut(8));tools.add(new JLabel("Width (platform / hazard)"));width.setMaximumSize(new Dimension(180,32));tools.add(width);tools.add(snap);tools.add(Box.createVerticalStrut(12));tools.add(select);
        button(tools,"Apply width",()->{if(selected>=0){var i=objects.get(selected);if(i.platform()||i.kind()==Kind.HAZARD){objects.set(selected,new Item(i.kind(),i.x(),i.y(),(Integer)width.getValue()));canvas.repaint();}}});
        button(tools,"Delete selected",()->{if(selected>=0){objects.remove(selected);selected=-1;canvas.repaint();}});
        tools.add(Box.createVerticalStrut(12));tools.add(new JLabel("<html>Spawn / goal: click<br>a static platform.<br><br>Scroll to see the<br>full vertical level.<br><br>Green = static<br>Blue = moving<br>Purple = fading<br>Gold = gem<br>Red = hazard</html>"));root.add(tools,BorderLayout.EAST);
        root.add(status,BorderLayout.SOUTH);dialog.setContentPane(root);dialog.pack();
        Rectangle screen=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();dialog.setSize(Math.min(dialog.getWidth(),screen.width),Math.min(dialog.getHeight(),screen.height));dialog.setLocationRelativeTo(owner);
        SwingUtilities.invokeLater(()->scroll.getVerticalScrollBar().setValue(scroll.getVerticalScrollBar().getMaximum()));dialog.setVisible(true);return result;
    }
    private void button(JPanel panel,String title,Runnable run){JButton b=new JButton(title);b.addActionListener(e->run.run());panel.add(b);}
    private void close(boolean play){draft=current();if(!play)result=null;dialog.dispose();}
    private CustomLevel current(){return new CustomLevel(name.getText(),(World)theme.getSelectedItem(),objects);}
    private void loadDraft(CustomLevel level){objects.clear();objects.addAll(level.items());name.setText(level.name());theme.setSelectedItem(level.theme());selected=-1;dragging=false;canvas.repaint();}
    private boolean validateDraft(boolean successMessage){var errors=current().validate();if(!errors.isEmpty()){status.setText("Invalid level — "+errors.size()+" issue(s)");JTextArea text=new JTextArea(String.join("\n",errors),12,50);text.setEditable(false);JOptionPane.showMessageDialog(dialog,new JScrollPane(text),"Validation issues",JOptionPane.WARNING_MESSAGE);return false;}status.setText("Valid static route from spawn to goal");if(successMessage)JOptionPane.showMessageDialog(dialog,"Static route validated. Playtest to verify timing and hazards.");return true;}
    private JFileChooser chooser(){var c=new JFileChooser();c.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("JSON level (*.json)","json"));return c;}
    private void load(){var c=chooser();if(c.showOpenDialog(dialog)!=JFileChooser.APPROVE_OPTION)return;try{CustomLevel level=LevelJson.load(c.getSelectedFile().toPath());if(JOptionPane.showConfirmDialog(dialog,"Replace current draft with this level?","Load level",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){loadDraft(level);status.setText("Loaded "+level.name());}}catch(IOException|IllegalArgumentException e){error(e);}}
    private void save(){if(!validateDraft(false))return;var c=chooser();if(c.showSaveDialog(dialog)!=JFileChooser.APPROVE_OPTION)return;Path file=c.getSelectedFile().toPath();if(!file.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".json"))file=Path.of(file+".json");if(java.nio.file.Files.exists(file)&&JOptionPane.showConfirmDialog(dialog,"Overwrite this file?","Save",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;try{LevelJson.save(file,current());status.setText("Saved "+file.getFileName());}catch(IOException|IllegalArgumentException e){error(e);}}
    private void error(Exception e){JOptionPane.showMessageDialog(dialog,e.getMessage(),"Level file error",JOptionPane.ERROR_MESSAGE);}
    private int snap(int v){return snap.isSelected()?Math.round(v/5f)*5:v;}
    private int hit(int x,int y){for(int i=objects.size()-1;i>=0;i--)if(objects.get(i).bounds().contains(x,y))return i;return -1;}
    private Item staticAt(int x,int y){for(int i=objects.size()-1;i>=0;i--){Item p=objects.get(i);if(p.kind()==Kind.STATIC&&p.bounds().contains(x,y))return p;}return null;}
    private void place(int x,int y){Kind kind=(Kind)palette.getSelectedItem();if(kind==Kind.SPAWN||kind==Kind.GOAL){Item p=staticAt(x,y);if(p==null){status.setText("Click a static platform for spawn / goal");return;}objects.removeIf(i->i.kind()==kind);objects.add(new Item(kind,p.x()+p.width()/2,p.y(),32));}else{if(objects.size()>=CustomLevel.MAX_ITEMS){status.setText("200-object limit reached");return;}int w=kind==Kind.GEM?14:(Integer)width.getValue();if(kind!=Kind.HAZARD&&kind!=Kind.GEM)w=Math.max(40,w);int h=kind==Kind.HAZARD?24:14;objects.add(new Item(kind,Math.max(0,Math.min(480-w,snap(x))),Math.max(CustomLevel.MIN_Y,Math.min(CustomLevel.MAX_Y-h,snap(y))),w));}selected=-1;canvas.repaint();}
    private final class Canvas extends JPanel {
        Canvas(){setPreferredSize(new Dimension(480,CustomLevel.MAX_Y-CustomLevel.MIN_Y));setBackground(new Color(32,29,57));MouseAdapter mouse=new MouseAdapter(){
            @Override public void mousePressed(MouseEvent e){int x=e.getX(),y=e.getY()+CustomLevel.MIN_Y;if(SwingUtilities.isRightMouseButton(e)){int i=hit(x,y);if(i>=0)objects.remove(i);selected=-1;repaint();return;}if(!SwingUtilities.isLeftMouseButton(e))return;if(select.isSelected()){selected=hit(x,y);dragging=selected>=0;if(dragging){Item i=objects.get(selected);offsetX=x-i.x();offsetY=y-i.y();if(i.platform()||i.kind()==Kind.HAZARD)width.setValue(i.width());}repaint();}else place(x,y);}
            @Override public void mouseDragged(MouseEvent e){if(!dragging||selected<0)return;Item i=objects.get(selected);int x=e.getX(),y=e.getY()+CustomLevel.MIN_Y;if(i.kind()==Kind.SPAWN||i.kind()==Kind.GOAL){Item p=staticAt(x,y);if(p!=null)objects.set(selected,new Item(i.kind(),p.x()+p.width()/2,p.y(),32));}else objects.set(selected,new Item(i.kind(),snap(x-offsetX),snap(y-offsetY),i.width()));repaint();}
            @Override public void mouseReleased(MouseEvent e){dragging=false;}
        };addMouseListener(mouse);addMouseMotionListener(mouse);}
        @Override protected void paintComponent(Graphics graphics){super.paintComponent(graphics);Graphics2D g=(Graphics2D)graphics.create();try{g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);g.setFont(UiTheme.font(Font.BOLD,10));g.setColor(new Color(255,255,255,25));for(int x=0;x<=480;x+=20)g.drawLine(x,0,x,getHeight());for(int y=0;y<=getHeight();y+=20)g.drawLine(0,y,480,y);
            for(int j=0;j<objects.size();j++){Item item=objects.get(j);Rectangle b=item.bounds();b.translate(0,-CustomLevel.MIN_Y);g.setColor(switch(item.kind()){case STATIC->new Color(116,227,174);case MOVING->new Color(96,165,250);case FADING->new Color(192,132,252);case GEM,GOAL->new Color(255,193,85);case HAZARD->new Color(240,90,70);case SPAWN->new Color(255,145,65);});if(item.kind()==Kind.GEM)g.fillPolygon(new int[]{b.x+7,b.x+14,b.x+7,b.x},new int[]{b.y,b.y+7,b.y+14,b.y+7},4);else g.fillRoundRect(b.x,b.y,b.width,b.height,5,5);if(item.kind()==Kind.SPAWN||item.kind()==Kind.GOAL){g.setColor(Color.BLACK);g.drawString(item.kind()==Kind.SPAWN?"START":"GOAL",b.x-3,b.y+15);}if(j==selected){g.setColor(Color.WHITE);g.drawRect(b.x-2,b.y-2,b.width+4,b.height+4);}}
        }finally{g.dispose();}}
    }
}
