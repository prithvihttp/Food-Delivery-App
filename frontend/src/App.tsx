import { useEffect, useState } from "react";
import axios from "axios";
import { Link, Navigate, Route, Routes, useNavigate } from "react-router-dom";
import { motion } from "framer-motion";
import { ArrowRight, Clock3, LogOut, MapPin, Search, ShoppingBag, Star, Utensils, X } from "lucide-react";
import { useAuthStore } from "./store";

type Food = { id: number; name: string; description: string; price: number; rating: number; prepMinutes: number; imageUrl: string; vegetarian: boolean };
type CartItem = { id: number; name: string; imageUrl: string; unitPrice: number; quantity: number; lineTotal: number };
type Cart = { items: CartItem[]; subtotal: number; discount: number; deliveryCharge: number; tax: number; total: number; couponCode: string | null };
type AuthResponse = { accessToken: string; refreshToken: string; role: string; email: string };
declare global {
  interface Window {
    Razorpay?: new (options: Record<string, unknown>) => { open: () => void };
  }
}

const api = axios.create({ baseURL: import.meta.env.VITE_API_URL ?? "http://localhost:8080" });
api.interceptors.request.use(config => {
  const token = useAuthStore.getState().accessToken;
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

function Brand() {
  return <Link className="brand" to="/"><span>F</span> FOODORA</Link>;
}

function AuthModal({ mode, close }: { mode: "login" | "register"; close: () => void }) {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const setSession = useAuthStore(state => state.setSession);
  const navigate = useNavigate();

  return <div className="modal-backdrop" role="dialog" aria-modal="true">
    <motion.form initial={{ opacity: 0, y: 12 }} animate={{ opacity: 1, y: 0 }} className="auth-modal"
      onSubmit={async event => {
        event.preventDefault();
        setBusy(true);
        setError("");
        try {
          const { data } = await api.post<AuthResponse>(`/api/v1/auth/${mode}`, { email, password });
          setSession(data.accessToken, data.refreshToken, data.role, data.email);
          close();
          if (data.role === "ADMIN") navigate("/admin");
          else if (data.role === "DELIVERY_BOY") navigate("/delivery");
        } catch {
          setError(mode === "login" ? "Invalid email or password." : "Registration could not be completed.");
        } finally { setBusy(false); }
      }}>
      <button type="button" className="modal-close" onClick={close} aria-label="Close"><X size={18}/></button>
      <p className="eyebrow">{mode === "login" ? "Welcome back" : "Create your table"}</p>
      <h2>{mode === "login" ? "Sign in to FOODORA" : "Join FOODORA"}</h2>
      <label>Email<input type="email" required value={email} onChange={event => setEmail(event.target.value)} /></label>
      <label>Password<input type="password" required minLength={8} value={password} onChange={event => setPassword(event.target.value)} /></label>
      {error && <p className="form-error">{error}</p>}
      <button className="primary-button" disabled={busy}>{busy ? "Please wait..." : mode === "login" ? "Sign in" : "Create account"}</button>
    </motion.form>
  </div>;
}

function CustomerApp() {
  const [foods, setFoods] = useState<Food[]>([]);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [authMode, setAuthMode] = useState<"login" | "register" | null>(null);
  const [cartCount, setCartCount] = useState(0);
  const accessToken = useAuthStore(state => state.accessToken);
  const role = useAuthStore(state => state.role);
  const clearSession = useAuthStore(state => state.clearSession);

  useEffect(() => {
    setLoading(true);
    setError("");
    api.get<{ content: Food[] }>("/api/v1/foods", { params: { search } })
      .then(({ data }) => setFoods(data.content))
      .catch(() => setError("We couldn't load the menu. Please try again."))
      .finally(() => setLoading(false));
  }, [search]);

  useEffect(() => {
    if (!accessToken) return;
    api.get<Cart>("/api/v1/cart").then(({ data }) =>
      setCartCount(data.items.reduce((sum, item) => sum + item.quantity, 0))).catch(() => setCartCount(0));
  }, [accessToken]);

  async function addToCart(foodId: number) {
    if (!accessToken) { setAuthMode("login"); return; }
    try {
      const { data } = await api.post<Cart>("/api/v1/cart/items", { foodId, quantity: 1 });
      setCartCount(data.items.reduce((sum, item) => sum + item.quantity, 0));
    } catch {
      setError("This item could not be added to the cart.");
    }
  }

  async function logout() {
    const refreshToken = useAuthStore.getState().refreshToken;
    if (refreshToken) {
      try { await api.post("/api/v1/auth/logout", { refreshToken }); } catch { /* clear local session regardless */ }
    }
    clearSession();
  }

  return <main>
    <nav className="nav"><Brand/><div className="location"><MapPin size={16}/> Delivering to <b>Koramangala</b></div>
      <div className="nav-actions"><Link className="icon-btn cart-link" to="/cart" aria-label="Shopping cart"><ShoppingBag size={20}/>{cartCount > 0 && <i>{cartCount}</i>}</Link>
        {accessToken ? <>
          {role === "ADMIN" && <Link className="admin-link" to="/admin">Admin dashboard</Link>}
          {role === "DELIVERY_BOY" && <Link className="admin-link" to="/delivery">Delivery dashboard</Link>}
          <button className="login" onClick={logout} title="Sign out"><LogOut size={17}/> Sign out</button>
        </> :
          <><button className="login" onClick={() => setAuthMode("login")}>Sign in</button><button className="register" onClick={() => setAuthMode("register")}>Join</button></>}
      </div>
    </nav>
    <section className="hero"><div className="hero-copy"><p className="eyebrow">Good food, right on time.</p><h1>Your next <em>favourite</em> meal is waiting.</h1><p className="subcopy">Discover standout dishes from the best local kitchens, delivered fresh to your door.</p><div className="search"><Search size={20}/><input aria-label="Search food" placeholder="Search for dishes or restaurants" value={search} onChange={event => setSearch(event.target.value)}/><button>Search</button></div><div className="promise"><span><Clock3 size={16}/> 25–35 min</span><span><Utensils size={16}/> 500+ local kitchens</span></div></div><motion.div initial={{ opacity: 0, scale: .96 }} animate={{ opacity: 1, scale: 1 }} className="hero-art"><div className="hero-orb"/><img src="https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=1000&q=85" alt="Colourful fresh food bowl"/></motion.div></section>
    <section className="content"><div className="section-heading"><div><p className="eyebrow">Curated for you</p><h2>Popular right now</h2></div><button className="see-all">See all <ArrowRight size={17}/></button></div>
      {loading ? <div className="empty">Loading today's favourites...</div> : error ? <div className="empty error-state"><p>{error}</p><button className="retry" onClick={() => setSearch(current => current)}>Try again</button></div> : foods.length === 0 ? <div className="empty">No dishes found. Try another search.</div> : <div className="cards">{foods.map(food => <motion.article initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} className="card" key={food.id}><div className="image-wrap"><img src={food.imageUrl} alt={food.name}/><span className="veg">{food.vegetarian ? "VEG" : "CHEF'S PICK"}</span><button className="add" onClick={() => addToCart(food.id)} aria-label={`Add ${food.name} to cart`}>+</button></div><div className="card-body"><div className="card-title"><h3>{food.name}</h3><span><Star size={14} fill="currentColor"/> {food.rating}</span></div><p>{food.description}</p><div className="meta"><b>₹{food.price.toFixed(2)}</b><span>{food.prepMinutes} min</span></div></div></motion.article>)}</div>}
    </section>
    <footer><Brand/><small>Made for moments worth savouring.</small></footer>
    {authMode && <AuthModal mode={authMode} close={() => setAuthMode(null)}/>}
  </main>;
}

function CartPage() {
  const [cart, setCart] = useState<Cart | null>(null);
  const [error, setError] = useState("");
  const accessToken = useAuthStore(state => state.accessToken);
  useEffect(() => {
    if (accessToken) api.get<Cart>("/api/v1/cart").then(({ data }) => setCart(data)).catch(() => setError("Could not load your cart."));
  }, [accessToken]);
  if (!accessToken) return <Navigate to="/" replace />;
  async function changeQuantity(foodId: number, quantity: number) {
    const { data } = await api.patch<Cart>(`/api/v1/cart/items/${foodId}?quantity=${quantity}`);
    setCart(data);
  }
  async function remove(foodId: number) {
    const { data } = await api.delete<Cart>(`/api/v1/cart/items/${foodId}`);
    setCart(data);
  }
  return <main className="dashboard-page"><Link className="brand" to="/">F <b>FOODORA</b></Link><h1>Your cart</h1>{error && <p className="form-error">{error}</p>} {!cart ? <p>Loading cart...</p> : cart.items.length === 0 ? <div className="empty">Your cart is empty.</div> : <div className="cart-layout"><section className="cart-list">{cart.items.map(item => <article className="cart-row" key={item.id}><div><h3>{item.name}</h3><p>₹{item.unitPrice.toFixed(2)}</p></div><div className="quantity"><button onClick={() => changeQuantity(item.id, Math.max(1, item.quantity - 1))}>−</button><span>{item.quantity}</span><button onClick={() => changeQuantity(item.id, Math.min(20, item.quantity + 1))}>+</button></div><button className="remove" onClick={() => remove(item.id)}>Remove</button></article>)}</section><aside className="summary"><h2>Order summary</h2><p><span>Subtotal</span><b>₹{cart.subtotal.toFixed(2)}</b></p><p><span>Discount</span><b>−₹{cart.discount.toFixed(2)}</b></p><p><span>Delivery</span><b>₹{cart.deliveryCharge.toFixed(2)}</b></p><p><span>Tax</span><b>₹{cart.tax.toFixed(2)}</b></p><hr/><p className="total"><span>Total</span><b>₹{cart.total.toFixed(2)}</b></p><Link className="primary-button" to="/checkout">Checkout</Link></aside></div>}</main>;
}

function CheckoutPage() {
  const navigate = useNavigate();
  const [addresses, setAddresses] = useState<Array<{ id: number; line1: string; city: string; postalCode: string; label: string }>>([]);
  const [addressId, setAddressId] = useState<number | null>(null);
  const [payment, setPayment] = useState("COD");
  const [error, setError] = useState("");
  const [showAddressForm, setShowAddressForm] = useState(false);
  const [addressLabel, setAddressLabel] = useState("Home");
  const [line1, setLine1] = useState("");
  const [line2, setLine2] = useState("");
  const [city, setCity] = useState("");
  const [stateName, setStateName] = useState("");
  const [postalCode, setPostalCode] = useState("");

  function loadAddresses() {
    api.get("/api/v1/customers/addresses").then(({ data }) => {
      setAddresses(data);
      if (data[0]) setAddressId(data[0].id);
    }).catch(() => setError("Could not load addresses."));
  }

  useEffect(loadAddresses, []);

  async function addAddress(event: React.FormEvent) {
    event.preventDefault();
    setError("");
    try {
      const { data } = await api.post("/api/v1/customers/addresses", {
        label: addressLabel,
        line1,
        line2,
        city,
        state: stateName,
        postalCode,
        latitude: null,
        longitude: null,
        defaultAddress: true
      });
      setAddressId(data.id);
      setShowAddressForm(false);
      loadAddresses();
    } catch {
      setError("Address could not be saved.");
    }
  }

  async function placeOrder() {
    if (!addressId) { setError("Add or select a delivery address."); return; }
    try {
      const key = crypto.randomUUID();
      const { data: order } = await api.post("/api/v1/orders", { addressId, idempotencyKey: key, paymentMethod: payment });
      if (payment === "RAZORPAY") {
        const { data: paymentRecord } = await api.post("/api/v1/payments", { orderId: order.id, method: "RAZORPAY" });
        if (!window.Razorpay || !paymentRecord.razorpayKeyId || !paymentRecord.razorpayOrderId) {
          throw new Error("Razorpay is not configured");
        }
        const checkout = new window.Razorpay({
          key: paymentRecord.razorpayKeyId,
          amount: paymentRecord.amount,
          currency: "INR",
          name: "FOODORA",
          description: order.orderNumber,
          order_id: paymentRecord.razorpayOrderId,
          handler: async (response: Record<string, string>) => {
            try {
              await api.post("/api/v1/payments/verify", {
                orderId: order.id,
                razorpayOrderId: response.razorpay_order_id,
                razorpayPaymentId: response.razorpay_payment_id,
                signature: response.razorpay_signature
              });
              navigate("/orders");
            } catch {
              setError("Payment verification failed.");
            }
          },
          theme: { color: "#FF6B35" }
        });
        checkout.open();
        return;
      }
      navigate("/orders");
    } catch (error) {
      if (axios.isAxiosError(error) && error.response?.status === 503) {
        setError("Online payment is unavailable until Razorpay test credentials are configured.");
      } else {
        setError("The order could not be placed.");
      }
    }
  }
  return <main className="dashboard-page"><Link className="brand" to="/">F <b>FOODORA</b></Link><h1>Checkout</h1>{error && <p className="form-error">{error}</p>}<div className="checkout-grid">
    <section><h2>Delivery address</h2>{addresses.map(address => <label className="address-choice" key={address.id}><input type="radio" checked={addressId === address.id} onChange={() => setAddressId(address.id)}/><span><b>{address.label}</b><small>{address.line1}, {address.city} {address.postalCode}</small></span></label>)}
      {!showAddressForm ? <button type="button" className="secondary-button" onClick={() => setShowAddressForm(true)}>+ Add address</button> :
      <form className="address-form" onSubmit={addAddress}>
        <label>Address label<input required value={addressLabel} onChange={event => setAddressLabel(event.target.value)}/></label>
        <label>Address line 1<input required value={line1} onChange={event => setLine1(event.target.value)}/></label>
        <label>Address line 2<input value={line2} onChange={event => setLine2(event.target.value)}/></label>
        <div className="address-fields"><label>City<input required value={city} onChange={event => setCity(event.target.value)}/></label><label>State<input required value={stateName} onChange={event => setStateName(event.target.value)}/></label></div>
        <label>Postal code<input required value={postalCode} onChange={event => setPostalCode(event.target.value)}/></label>
        <div className="address-actions"><button type="button" className="secondary-button" onClick={() => setShowAddressForm(false)}>Cancel</button><button type="submit" className="primary-button">Save address</button></div>
      </form>}
    </section>
    <section><h2>Payment</h2><label className="address-choice"><input type="radio" checked={payment === "COD"} onChange={() => setPayment("COD")}/><span><b>Cash on delivery</b><small>Pay when your order arrives</small></span></label><label className="address-choice"><input type="radio" checked={payment === "RAZORPAY"} onChange={() => setPayment("RAZORPAY")}/><span><b>Online payment</b><small>Razorpay test mode: UPI, card or net banking</small></span></label></section>
  </div><button className="primary-button" onClick={placeOrder}>Place order</button></main>;
}

function OrdersPage() {
  const [orders, setOrders] = useState<Array<{ id: number; orderNumber: string; status: string; total: number; createdAt: string }>>([]);
  useEffect(() => {
    const load = () => api.get("/api/v1/orders").then(({ data }) => setOrders(data.content)).catch(() => setOrders([]));
    load();
    const timer = window.setInterval(load, 5000);
    return () => window.clearInterval(timer);
  }, []);
  return <main className="dashboard-page"><Link className="brand" to="/">F <b>FOODORA</b></Link><h1>Your orders</h1>{orders.length === 0 ? <div className="empty">No orders yet.</div> : <div className="order-list">{orders.map(order => <article key={order.id}><div><b>{order.orderNumber}</b><small>{new Date(order.createdAt).toLocaleString()}</small></div><span>{order.status}</span><strong>₹{order.total.toFixed(2)}</strong></article>)}</div>}</main>;
}

function RoleDashboard() {
  const role = useAuthStore(state => state.role);
  const navigate = useNavigate();
  const [summary, setSummary] = useState<{totalOrders:number;totalCustomers:number;totalFoods:number;pendingOrders:number;completedOrders:number;cancelledOrders:number}|null>(null);
  const [foodSaved, setFoodSaved] = useState("");
  const [foodName, setFoodName] = useState("");
  const [foodDescription, setFoodDescription] = useState("");
  const [foodPrice, setFoodPrice] = useState("250");
  const [foodImage, setFoodImage] = useState("https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=900&q=85");
  const [assignments, setAssignments] = useState<Array<{id:number;orderId:number;orderNumber:string;status:string;address:string}>>([]);
  const [deliveryMessage, setDeliveryMessage] = useState("");
  const [adminOrders, setAdminOrders] = useState<Array<{id:number;orderNumber:string;status:string;customerEmail:string}>>([]);
  const [partners, setPartners] = useState<Array<{id:number;email:string}>>([]);
  useEffect(() => {
    if (!useAuthStore.getState().accessToken) navigate("/");
  }, [navigate]);
  useEffect(() => {
    if (role === "ADMIN") api.get("/api/v1/admin/summary").then(({data}) => setSummary(data)).catch(() => setSummary(null));
  }, [role]);
  useEffect(() => {
    if (role !== "ADMIN") return;
    Promise.all([
      api.get("/api/v1/admin/delivery/orders"),
      api.get("/api/v1/admin/delivery/partners")
    ]).then(([ordersResponse, partnersResponse]) => {
      setAdminOrders(ordersResponse.data);
      setPartners(partnersResponse.data);
    }).catch(() => { setAdminOrders([]); setPartners([]); });
  }, [role]);
  async function confirmOrder(orderId: number) {
    try {
      await api.post(`/api/v1/admin/delivery/orders/${orderId}/confirm`);
      setAdminOrders((await api.get("/api/v1/admin/delivery/orders")).data);
    } catch { setDeliveryMessage("Order could not be confirmed."); }
  }
  async function assignOrder(orderId: number, partnerId: number) {
    try {
      await api.post("/api/v1/admin/delivery/assignments", { orderId, partnerId });
      setDeliveryMessage("Delivery assigned successfully.");
      setAdminOrders((await api.get("/api/v1/admin/delivery/orders")).data);
    } catch { setDeliveryMessage("Order could not be assigned."); }
  }
  useEffect(() => {
    if (role !== "DELIVERY_BOY") return;
    const load = () => api.get("/api/v1/delivery/assignments")
      .then(({ data }) => setAssignments(data)).catch(() => setAssignments([]));
    load();
    const timer = window.setInterval(load, 5000);
    return () => window.clearInterval(timer);
  }, [role]);
  async function deliveryAction(assignmentId: number, action: "accept"|"reject", status?: string) {
    setDeliveryMessage("");
    try {
      if (status) await api.patch(`/api/v1/delivery/assignments/${assignmentId}/status`, { status });
      else if (action === "accept") await api.post(`/api/v1/delivery/assignments/${assignmentId}/accept`);
      else if (action === "reject") await api.post(`/api/v1/delivery/assignments/${assignmentId}/reject`);
      setAssignments((await api.get("/api/v1/delivery/assignments")).data);
    } catch (error) {
      setDeliveryMessage(axios.isAxiosError(error) ? "The delivery action could not be completed." : "Unexpected error.");
    }
  }
  async function addFood(event: React.FormEvent) {
    event.preventDefault();
    setFoodSaved("");
    try {
      await api.post("/api/v1/admin/foods", {
        name: foodName,
        description: foodDescription,
        price: Number(foodPrice),
        rating: 4.5,
        prepMinutes: 25,
        imageUrl: foodImage,
        vegetarian: true,
        available: true,
        categoryId: 1
      });
      setFoodName("");
      setFoodDescription("");
      setFoodSaved("Food added successfully.");
      api.get("/api/v1/admin/summary").then(({ data }) => setSummary(data));
    } catch {
      setFoodSaved("Food could not be added.");
    }
  }
  if (role === "ADMIN") return <main className="dashboard-page"><h1>Admin command centre</h1>{deliveryMessage && <p className={deliveryMessage.includes("successfully") ? "success-state" : "form-error"}>{deliveryMessage}</p>}{!summary ? <p>Loading real PostgreSQL metrics...</p> : <div className="stat-grid"><article><small>Total orders</small><b>{summary.totalOrders}</b></article><article><small>Customers</small><b>{summary.totalCustomers}</b></article><article><small>Food items</small><b>{summary.totalFoods}</b></article><article><small>Pending</small><b>{summary.pendingOrders}</b></article><article><small>Completed</small><b>{summary.completedOrders}</b></article><article><small>Cancelled</small><b>{summary.cancelledOrders}</b></article></div>}<section className="order-list admin-orders"><h2>Delivery operations</h2>{adminOrders.map(order => <article key={order.id}><div><b>{order.orderNumber}</b><small>{order.customerEmail}</small></div><span>{order.status}</span><div className="delivery-actions">{order.status === "PLACED" && <button className="primary-button" onClick={() => confirmOrder(order.id)}>Confirm order</button>}{order.status === "CONFIRMED" && partners.map(partner => <button key={partner.id} className="secondary-button" onClick={() => assignOrder(order.id,partner.id)}>Assign {partner.email}</button>)}</div></article>)}</section><form className="auth-modal add-food-form" onSubmit={addFood}><p className="eyebrow">Food management</p><h2>Add a food item</h2><label>Name<input required value={foodName} onChange={event => setFoodName(event.target.value)}/></label><label>Description<textarea required value={foodDescription} onChange={event => setFoodDescription(event.target.value)}/></label><label>Price (₹)<input required type="number" min="0.01" step="0.01" value={foodPrice} onChange={event => setFoodPrice(event.target.value)}/></label><label>Image URL<input required type="url" value={foodImage} onChange={event => setFoodImage(event.target.value)}/></label>{foodSaved && <p className={foodSaved.includes("successfully") ? "success-state" : "form-error"}>{foodSaved}</p>}<button className="primary-button" type="submit">Add food</button></form></main>;
  if (role === "DELIVERY_BOY") return <main className="dashboard-page"><h1>Delivery workspace</h1>{deliveryMessage && <p className="form-error">{deliveryMessage}</p>}<section className="order-list">{assignments.length === 0 ? <div className="empty">No assigned deliveries yet.</div> : assignments.map(assignment => <article key={assignment.id}><div><b>{assignment.orderNumber}</b><small>{assignment.address}</small></div><span>{assignment.status}</span><div className="delivery-actions">{assignment.status === "ASSIGNED" && <><button className="primary-button" onClick={() => deliveryAction(assignment.id,"accept")}>Accept</button><button className="secondary-button" onClick={() => deliveryAction(assignment.id,"reject")}>Reject</button></>}{assignment.status === "ACCEPTED" && <button className="primary-button" onClick={() => deliveryAction(assignment.id,"accept","PICKED_UP")}>Mark picked up</button>} {assignment.status === "PICKED_UP" && <button className="primary-button" onClick={() => deliveryAction(assignment.id,"accept","OUT_FOR_DELIVERY")}>Out for delivery</button>} {assignment.status === "OUT_FOR_DELIVERY" && <button className="primary-button" onClick={() => deliveryAction(assignment.id,"accept","DELIVERED")}>Mark delivered</button>}</div></article>)}</section></main>;
  return <Navigate to="/orders" replace />;
}

export function App() {
  return <Routes>
    <Route path="/" element={<CustomerApp/>}/>
    <Route path="/cart" element={<CartPage/>}/>
    <Route path="/checkout" element={<CheckoutPage/>}/>
    <Route path="/orders" element={<OrdersPage/>}/>
    <Route path="/admin" element={<RoleDashboard/>}/>
    <Route path="/delivery" element={<RoleDashboard/>}/>
  </Routes>;
}
