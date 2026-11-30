package com.adventureplatformer.view;
import com.adventureplatformer.analytics.*;
import javax.swing.*;
import java.awt.*;
import java.util.Locale;

/** Modal dashboard available from the world menu; background synchronization never blocks painting. */
public final class AnalyticsDialog {
    private AnalyticsDialog(){}
    public static void show(JFrame owner,AnalyticsService service,int completed){
        JDialog dialog=new JDialog(owner,"Player Performance Analytics",true);
        JPanel content=new JPanel(new BorderLayout(12,12));content.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        JLabel status=new JLabel();JTextArea metrics=new JTextArea(12,30);metrics.setEditable(false);metrics.setFont(new Font(Font.MONOSPACED,Font.PLAIN,14));
        Chart chart=new Chart();
        Runnable render=()->{var a=service.summary(completed);status.setText(service.status());metrics.setText(String.format(Locale.ROOT,
            "Games played:       %d%nHighest score:      %d%nAverage score:      %.1f%nActive playtime:    %dm %ds%nWorlds completed:   %d/4%nGems collected:     %d%nGravity switches:   %d%nRewind episodes:    %d%nShadow clones:      %d%nLandings / falls:   %d / %d%nDifficulty changes: %d%nCompletion rate:    %.1f%% (adventure)",a.games(),a.highest(),a.average(),a.durationMs()/60000,a.durationMs()/1000%60,a.worldsCompleted(),a.gems(),a.gravity(),a.rewinds(),a.clones(),a.landings(),a.falls(),a.changes(),a.completionRate()));chart.scores=a.recentScores();chart.repaint();};
        JPanel top=new JPanel(new BorderLayout());top.add(new JLabel("PLAYER PERFORMANCE"),BorderLayout.NORTH);top.add(status,BorderLayout.SOUTH);content.add(top,BorderLayout.NORTH);JPanel body=new JPanel(new BorderLayout());body.add(new JScrollPane(metrics),BorderLayout.NORTH);body.add(chart,BorderLayout.CENTER);content.add(body,BorderLayout.CENTER);
        JButton refresh=new JButton("Sync / refresh"),close=new JButton("Close");JPanel buttons=new JPanel();buttons.add(refresh);buttons.add(close);content.add(buttons,BorderLayout.SOUTH);
        refresh.addActionListener(e->{refresh.setEnabled(false);service.refresh(completed,a->{if(dialog.isDisplayable()){render.run();refresh.setEnabled(true);}});});close.addActionListener(e->dialog.dispose());
        dialog.getRootPane().registerKeyboardAction(e->dialog.dispose(),KeyStroke.getKeyStroke("ESCAPE"),JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);dialog.setContentPane(content);render.run();
        Timer timer=new Timer(500,e->render.run());timer.start();dialog.pack();dialog.setLocationRelativeTo(owner);dialog.setVisible(true);timer.stop();
    }
    private static final class Chart extends JPanel {
        java.util.List<Integer> scores=java.util.List.of();
        Chart(){setPreferredSize(new Dimension(360,150));}
        @Override protected void paintComponent(Graphics g){super.paintComponent(g);g.setColor(getForeground());g.drawString("Recent attempt scores (oldest to newest)",8,15);if(scores.isEmpty()){g.drawString("No recorded attempts yet",8,45);return;}int max=Math.max(1,scores.stream().mapToInt(Integer::intValue).max().orElse(1));int w=getWidth()-32,h=getHeight()-55;g.drawString(""+max,8,30);g.drawLine(16,h+30,w+16,h+30);g.setColor(new Color(45,125,205));int px=0,py=0;for(int i=0;i<scores.size();i++){int x=16+i*w/Math.max(1,scores.size()-1),y=30+h-(int)(h*(double)scores.get(i)/max);if(i>0)g.drawLine(px,py,x,y);g.fillOval(x-3,y-3,6,6);px=x;py=y;}}
    }
}
