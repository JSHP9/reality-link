package kr.realitylink.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import kr.realitylink.common.ItemAcquiredListener;
import kr.realitylink.common.ItemType;

public class InventoryPanel extends JPanel implements ItemAcquiredListener {
	private ImageIcon inventoryImage, popupImage;
	private JLabel label;
	private JPopupMenu popup;
	private boolean mouseOnPopup;
	private ArrayList<ItemType> inventory = new ArrayList<>();
	private int selectedSlotIndex = -1;
	private int hoveredSlotIndex = -1;
	private Timer closeTimer;
	private Runnable onKeyUse;

	// 인벤토리 배경의 기준 크기와 슬롯 위치
	private static final int INVENTORY_WIDTH = 100;
	private static final int INVENTORY_HEIGHT = 560;
	private static final int FIRST_SLOT_CENTER_Y = 50;
	private static final double SLOT_GAP = 92.5;
	private static final int SLOT_SIZE = 50;
	private static final int MAX_SLOTS = 6;

	public InventoryPanel() {
		setLayout(new BorderLayout());
		inventoryImage = new ImageIcon(getClass().getResource("/assets/room/inventory.png"));
		
		inventory.add(ItemType.CUP);
		inventory.add(ItemType.SCISSORS);
		inventory.add(ItemType.PHONE);

		// 인벤토리
		label = new JLabel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);

				// 인벤토리 그리기
				g.drawImage(inventoryImage.getImage(), 0, 0, getWidth(), getHeight(), this);

				// 인벤토리에 획득한 아이템 배치
				for (int i = 0; i < inventory.size(); ++i) {
					ItemType item = inventory.get(i);
					if (item != null) {
						ImageIcon itemImage = item.image();
						Rectangle slot = getSlotBounds(i);
						g.drawImage(itemImage.getImage(), slot.x, slot.y, slot.width, slot.height, this);
						if (i == selectedSlotIndex) {
							g.drawRect(slot.x, slot.y, slot.width - 1, slot.height - 1);
						}
					}
				}
			}
		};

		add(label, BorderLayout.CENTER);

		// 타이머
		closeTimer = new Timer(150, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (!mouseOnPopup) {
					hoveredSlotIndex = -1;

					if (popup != null) {
						popup.setVisible(false);
					}
				}
			}
		});

		closeTimer.setRepeats(false);

		MouseAdapter MouseHandler = new MouseAdapter() {
			// 인벤토리 클릭 상호작용 배치
			@Override
			public void mouseClicked(MouseEvent e) {
				// 우클릭시 선택 해제
				if (SwingUtilities.isRightMouseButton(e)) {
					System.out.println("선택해제됨.");
					selectedSlotIndex = -1;
					label.repaint();
					return;
				}

				// 아이템 좌클릭시 해당 아이템 선택
				if (SwingUtilities.isLeftMouseButton(e)) {
					for (int i = 0; i < inventory.size(); ++i) {
						Rectangle slot = getSlotBounds(i);
						if (slot.contains(e.getPoint()) && inventory.get(i) != null) {
							selectedSlotIndex = i;
							System.out.println(inventory.get(i) + " 선택됨.");
							label.repaint();
							return;
						}
					}
					return;
				}
			}

			// 인벤토리에 마우스 호버 상호작용 배치
			@Override
			public void mouseMoved(MouseEvent e) {
				for (int i = 0; i < inventory.size(); ++i) {
					Rectangle slot = getSlotBounds(i);
					if (slot.contains(e.getPoint())
							&& inventory.get(i) != null && inventory.get(i).hasPopup()) {
						closeTimer.stop();
						mouseOnPopup = false;
						if (hoveredSlotIndex != i || popup == null || !popup.isVisible()) {

							hoveredSlotIndex = i;

							if (popup != null) {
								popup.setVisible(false);
							}

							popup = createItemPopup(inventory.get(i));

							// 선택한 슬롯 왼쪽에 팝업 표시
							Dimension popupSize = popup.getPreferredSize();
							int popupY = Math.max(0, Math.min(slot.y - 40, label.getHeight() - popupSize.height));
							popup.show(label, slot.x - popupSize.width, popupY);
						}
						return;
					}
				}

				if (popup != null && popup.isVisible() && !closeTimer.isRunning()) {
					closeTimer.restart();
				}
			}

			// 마우스가 아이템 밖으로 나갔을 때 초기화
			@Override
			public void mouseExited(MouseEvent e) {
				if (popup != null && popup.isVisible() && !closeTimer.isRunning()) {
					closeTimer.restart();
				}
			}
		};

		label.addMouseListener(MouseHandler);
		label.addMouseMotionListener(MouseHandler);
	}

	// 창 높이에 맞춰 인벤토리 배경의 가로세로 비율 유지
	@Override
	public Dimension getPreferredSize() {
		int height = getParent() == null ? 0 : getParent().getHeight();
		int width = height > 0 ? (int) Math.round((double) height * INVENTORY_WIDTH / INVENTORY_HEIGHT)
				: INVENTORY_WIDTH;
		return new Dimension(width, 0);
	}

	// 아이템 표시와 마우스 판정에 같은 슬롯 좌표 사용
	private Rectangle getSlotBounds(int index) {
		double scaleX = (double) label.getWidth() / INVENTORY_WIDTH;
		double scaleY = (double) label.getHeight() / INVENTORY_HEIGHT;
		int size = (int) Math.round(SLOT_SIZE * Math.min(scaleX, scaleY));
		int x = (label.getWidth() - size) / 2;
		int y = (int) Math.round((FIRST_SLOT_CENTER_Y + index * SLOT_GAP) * scaleY - size / 2.0);
		return new Rectangle(x, y, size, size);
	}

	private JPopupMenu createItemPopup(ItemType item) {

		popup = new JPopupMenu();
		popupImage = new ImageIcon(getClass().getResource("/assets/items/popup.png"));

		JLabel popupLabel = new JLabel(popupImage) {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				g.setColor(java.awt.Color.WHITE);
				g.setFont(new java.awt.Font("맑은 고딕", java.awt.Font.BOLD, (int) (getWidth() * 0.095)));
				g.drawString(item.displayName(), (int) (getWidth() * 0.265), (int) (getHeight() * 0.227));

				g.setFont(new java.awt.Font("맑은 고딕", java.awt.Font.PLAIN, 18));
				g.setColor(java.awt.Color.WHITE);
				if (item == ItemType.BOOK) {
					g.drawString("무언가 적어넣을 수 있을 것 같다.", (int) (getWidth() * 0.106), (int) (getHeight() * 0.39));
				} else if (item == ItemType.KEY) {
					g.drawString("형태가 마음대로 변하는 이상한 열쇠다.", (int) (getWidth() * 0.106), (int) (getHeight() * 0.39));
				}

			}
		};
		popupLabel.setPreferredSize(new Dimension(378, 308));
		popup.add(popupLabel);

		MouseAdapter MouseHandler = new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				mouseOnPopup = true;
				closeTimer.stop();
			}

			@Override
			public void mouseExited(MouseEvent e) {
				mouseOnPopup = false;
				closeTimer.restart();
			}

			public void mouseClicked(MouseEvent e) {
				double x = (double) e.getX() / popupLabel.getWidth();
				double y = (double) e.getY() / popupLabel.getHeight();

				if (SwingUtilities.isLeftMouseButton(e) && x >= 0.302 && x <= 0.608 && y >= 0.773 && y <= 0.932) {
					System.out.println(item.displayName() + " 사용");
					if (item == ItemType.KEY) {
					    if (onKeyUse != null) {
					        popup.setVisible(false);
					        onKeyUse.run();
					    }
					}
				}
			}
		};

		popup.addMouseListener(MouseHandler);

		return popup;
	}

	// 선택한 아이템 불러오기
	public ItemType getSelectedItem() {
		if (selectedSlotIndex < 0 || selectedSlotIndex >= inventory.size()) {
			return null;
		}
		return inventory.get(selectedSlotIndex);
	}

	// 아이템 획득 가능한지 여부 판정 + 추가 가능한 경우 추가
	@Override
	public boolean onItemAcquired(ItemType item) {
		if (item == null || inventory.contains(item)) {
			return false;
		}

		for (int i = 0; i < inventory.size(); ++i) {
			if (inventory.get(i) == null) {
				inventory.set(i, item);
				System.out.println(item + " 얻음.");
				label.repaint();
				return true;
			}
		}
		
		if (inventory.size() < MAX_SLOTS) {
			inventory.add(item);
			System.out.println(item + " 얻음.");
			label.repaint();
			return true;
		} else {
			System.out.println("인벤토리 가득 참.");
		}
		
		return false;
	}
	
	// 외부 명령 저장 (열쇠 화면 전환용)
	public void setOnKeyUse(Runnable onKeyUse) {
	    this.onKeyUse = onKeyUse;
	}

	// 선택한 아이템 소모
	public void removeSelectedItem() {
		if (selectedSlotIndex != -1) {
			inventory.set(selectedSlotIndex, null);
			selectedSlotIndex = -1;
			label.repaint();
		} else {
			return;
		}
	}

	// 선택한 아이템 항목 초기화
	public void clearSelection() {
		selectedSlotIndex = -1;
		label.repaint();
		return;
	}
}
