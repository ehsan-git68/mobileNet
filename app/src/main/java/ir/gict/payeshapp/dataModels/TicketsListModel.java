package ir.gict.payeshapp.dataModels;

public class TicketsListModel {
    private final Integer ticketId;
    private final Integer relatedTicket;
    private final String ticketTitle;
    private final String ticketText;
    private final String ticketSender;
    private final String ticketTimestamp;

    public TicketsListModel(Integer ticketId,Integer relatedTicket,
                            String ticketTitle, String ticketText ,
                            String ticketSender, String ticketTimestamp)
    {
        this.ticketId = ticketId;
        this.relatedTicket = relatedTicket;
        this.ticketTitle = ticketTitle;
        this.ticketText = ticketText;
        this.ticketSender = ticketSender;
        this.ticketTimestamp = ticketTimestamp;
    }

    public Integer getTicketId() { return ticketId;}
    public Integer getRelatedTicket() {return relatedTicket;}
    public String getTicketTitle() {return ticketTitle;}
    public String getTicketText() {return ticketText;}
    public String getTicketSender() {return ticketSender;}
    public String getTicketTimestamp() {return ticketTimestamp;}

}
